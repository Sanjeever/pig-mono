package com.pig4cloud.pig.auth.mobile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.regex.Pattern;

@Service
@ConditionalOnProperty(prefix = "pig.mobile-auth", name = "enabled", havingValue = "true")
class MobileSessions {

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final Pattern SESSION_ID = Pattern.compile("[A-Za-z0-9_-]{43}");

    private static final DefaultRedisScript<Long> REPLACE = new DefaultRedisScript<>("""
            local remaining = redis.call('PTTL', KEYS[1])
            if remaining <= 0 then return 0 end
            local session = cjson.decode(redis.call('GET', KEYS[1]))
            if session.refreshToken ~= ARGV[1] then return 0 end
            if ARGV[2] == '' then return redis.call('DEL', KEYS[1]) end
            redis.call('PSETEX', KEYS[1], remaining, ARGV[2])
            return 1
            """, Long.class);

    private final StringRedisTemplate redis;

    private final ObjectMapper json;

    private final MobileTokenService tokens;

    MobileSessions(StringRedisTemplate redis, ObjectMapper json, MobileTokenService tokens) {
        this.redis = redis;
        this.json = json;
        this.tokens = tokens;
    }

    String startH5(String code, String verifier, String redirectUri) {
        return create(false, tokens.exchangeH5(code, verifier, redirectUri)).id();
    }

    MiniTokens startMini(String code) {
        return create(true, tokens.loginWeixin(code)).miniTokens();
    }

    String resolveH5(String id) {
        Session session = read(id, false);
        if (session == null) {
            return null;
        }
        if (session.accessExpiresAt() > Instant.now().getEpochSecond()) {
            return session.accessToken();
        }
        Session updated = rotate(session);
        if (updated == null) {
            updated = read(id, false);
        }
        return updated == null ? null : updated.accessToken();
    }

    MiniTokens refreshMini(String credential) {
        Session session = read(miniSessionId(credential), true);
        if (session == null || !session.miniCredential().equals(credential)) {
            return null;
        }
        Session updated = rotate(session);
        return updated == null ? null : updated.miniTokens();
    }

    void endH5(String id) {
        end(id, false);
    }

    void endMini(String credential) {
        // 不透明会话 ID 保持稳定，允许退出撤销与本次退出同时完成的刷新。
        end(miniSessionId(credential), true);
    }

    static String randomValue() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private Session create(boolean miniProgram, OAuth2AccessTokenAuthenticationToken token) {
        Session session = sessionFrom(randomValue(), miniProgram,
                Instant.now().plus(MobileAuthProperties.SESSION_LIFETIME).getEpochSecond(), token);
        try {
            redis.opsForValue().set(key(session.id()), encode(session), MobileAuthProperties.SESSION_LIFETIME);
        }
        catch (RuntimeException exception) {
            tokens.revoke(session.refreshToken());
            throw exception;
        }
        return session;
    }

    private Session rotate(Session previous) {
        long remaining = previous.expiresAt() - Instant.now().getEpochSecond();
        if (remaining <= 0) {
            return null;
        }
        OAuth2AccessTokenAuthenticationToken token;
        try {
            token = tokens.refresh(previous.miniProgram(), previous.refreshToken(), Duration.ofSeconds(remaining));
        }
        catch (OAuth2AuthenticationException exception) {
            if (OAuth2ErrorCodes.INVALID_GRANT.equals(exception.getError().getErrorCode())) {
                replace(previous, null);
                return null;
            }
            throw exception;
        }
        Session next = sessionFrom(previous.id(), previous.miniProgram(), previous.expiresAt(), token);
        if (!replace(previous, next)) {
            tokens.revoke(next.refreshToken());
            return null;
        }
        tokens.revoke(previous.refreshToken());
        return next;
    }

    private void end(String id, boolean miniProgram) {
        Session session = read(id, miniProgram);
        while (session != null) {
            if (replace(session, null)) {
                tokens.revoke(session.refreshToken());
                return;
            }
            session = read(id, miniProgram);
        }
    }

    private Session read(String id, boolean miniProgram) {
        if (id == null || !SESSION_ID.matcher(id).matches()) {
            return null;
        }
        String value = redis.opsForValue().get(key(id));
        if (value == null) {
            return null;
        }
        try {
            Session session = json.readValue(value, Session.class);
            return session.miniProgram() == miniProgram && session.expiresAt() > Instant.now().getEpochSecond()
                    ? session : null;
        }
        catch (JsonProcessingException exception) {
            throw new IllegalStateException("无法读取移动端会话", exception);
        }
    }

    private boolean replace(Session previous, Session next) {
        return Long.valueOf(1)
            .equals(redis.execute(REPLACE, List.of(key(previous.id())), previous.refreshToken(),
                    next == null ? "" : encode(next)));
    }

    private String encode(Session session) {
        try {
            return json.writeValueAsString(session);
        }
        catch (JsonProcessingException exception) {
            throw new IllegalStateException("无法保存移动端会话", exception);
        }
    }

    private static Session sessionFrom(String id, boolean miniProgram, long expiresAt,
            OAuth2AccessTokenAuthenticationToken token) {
        return new Session(id, miniProgram, token.getAccessToken().getTokenValue(),
                token.getRefreshToken().getTokenValue(), token.getAccessToken().getExpiresAt().getEpochSecond(),
                expiresAt);
    }

    private static String key(String id) {
        return "pig:mobile:session:" + id;
    }

    private static String miniSessionId(String credential) {
        return credential != null && credential.length() > 44 && credential.charAt(43) == '.'
                ? credential.substring(0, 43) : null;
    }

    private record Session(String id, boolean miniProgram, String accessToken, String refreshToken,
            long accessExpiresAt, long expiresAt) {

        String miniCredential() {
            return id + "." + refreshToken;
        }

        MiniTokens miniTokens() {
            return new MiniTokens(accessToken, miniCredential());
        }

    }

    record MiniTokens(String accessToken, String refreshToken) {
    }

}
