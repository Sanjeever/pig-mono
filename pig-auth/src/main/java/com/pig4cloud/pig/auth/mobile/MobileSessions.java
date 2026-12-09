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
        return create(false, tokens.exchangeH5(code, verifier, redirectUri)).getId();
    }

    MiniTokens startMini(String code) {
        return create(true, tokens.loginWeixin(code)).miniTokens();
    }

    String resolveH5(String id) {
        MobileSession session = read(id, false);
        if (session == null) {
            return null;
        }
        if (session.getAccessExpiresAt() > Instant.now().getEpochSecond()) {
            return session.getAccessToken();
        }
        MobileSession updated = rotate(session);
        if (updated == null) {
            updated = read(id, false);
        }
        return updated == null ? null : updated.getAccessToken();
    }

    MiniTokens refreshMini(String credential) {
        MobileSession session = read(miniSessionId(credential), true);
        if (session == null || !session.miniCredential().equals(credential)) {
            return null;
        }
        MobileSession updated = rotate(session);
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

    private MobileSession create(boolean miniProgram, OAuth2AccessTokenAuthenticationToken token) {
        MobileSession session = sessionFrom(randomValue(), miniProgram,
                Instant.now().plus(MobileAuthProperties.SESSION_LIFETIME).getEpochSecond(), token);
        try {
            redis.opsForValue().set(key(session.getId()), encode(session), MobileAuthProperties.SESSION_LIFETIME);
        }
        catch (RuntimeException exception) {
            tokens.revoke(session.getRefreshToken());
            throw exception;
        }
        return session;
    }

    private MobileSession rotate(MobileSession previous) {
        long remaining = previous.getExpiresAt() - Instant.now().getEpochSecond();
        if (remaining <= 0) {
            return null;
        }
        OAuth2AccessTokenAuthenticationToken token;
        try {
            token = tokens.refresh(previous.isMiniProgram(), previous.getRefreshToken(), Duration.ofSeconds(remaining));
        }
        catch (OAuth2AuthenticationException exception) {
            if (OAuth2ErrorCodes.INVALID_GRANT.equals(exception.getError().getErrorCode())) {
                replace(previous, null);
                return null;
            }
            throw exception;
        }
        MobileSession next = sessionFrom(previous.getId(), previous.isMiniProgram(), previous.getExpiresAt(), token);
        if (!replace(previous, next)) {
            tokens.revoke(next.getRefreshToken());
            return null;
        }
        tokens.revoke(previous.getRefreshToken());
        return next;
    }

    private void end(String id, boolean miniProgram) {
        MobileSession session = read(id, miniProgram);
        while (session != null) {
            if (replace(session, null)) {
                tokens.revoke(session.getRefreshToken());
                return;
            }
            session = read(id, miniProgram);
        }
    }

    private MobileSession read(String id, boolean miniProgram) {
        if (id == null || !SESSION_ID.matcher(id).matches()) {
            return null;
        }
        String value = redis.opsForValue().get(key(id));
        if (value == null) {
            return null;
        }
        try {
            MobileSession session = json.readValue(value, MobileSession.class);
            return session.isMiniProgram() == miniProgram && session.getExpiresAt() > Instant.now().getEpochSecond()
                    ? session : null;
        }
        catch (JsonProcessingException exception) {
            throw new IllegalStateException("无法读取移动端会话", exception);
        }
    }

    private boolean replace(MobileSession previous, MobileSession next) {
        return Long.valueOf(1)
            .equals(redis.execute(REPLACE, List.of(key(previous.getId())), previous.getRefreshToken(),
                    next == null ? "" : encode(next)));
    }

    private String encode(MobileSession session) {
        try {
            return json.writeValueAsString(session);
        }
        catch (JsonProcessingException exception) {
            throw new IllegalStateException("无法保存移动端会话", exception);
        }
    }

    private static MobileSession sessionFrom(String id, boolean miniProgram, long expiresAt,
            OAuth2AccessTokenAuthenticationToken token) {
        return new MobileSession(id, miniProgram, token.getAccessToken().getTokenValue(),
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

}
