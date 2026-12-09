package com.pig4cloud.pig.auth.mobile;

import cn.hutool.crypto.digest.DigestUtil;
import com.pig4cloud.pig.common.core.constant.SecurityConstants;
import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.security.annotation.Inner;
import com.pig4cloud.pig.common.security.util.OAuth2ErrorCodesExpand;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.core.endpoint.PkceParameterNames;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.Serializable;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

@RestController
@Inner(false)
@RequestMapping("/mobile-auth")
@ConditionalOnProperty(prefix = "pig.mobile-auth", name = "enabled", havingValue = "true")
class MobileAuthController {

    private static final String LOGIN = MobileAuthController.class.getName() + ".login";

    private static final String H5_HOME = "/mobile/";

    private final MobileAuthProperties properties;

    private final MobileSessions sessions;

    private final MobileH5SessionTokenResolver h5;

    MobileAuthController(MobileAuthProperties properties, MobileSessions sessions, MobileH5SessionTokenResolver h5) {
        this.properties = properties;
        this.sessions = sessions;
        this.h5 = h5;
    }

    @GetMapping("/h5/login")
    ResponseEntity<Void> loginH5(HttpServletRequest request) {
        LoginAttempt attempt = new LoginAttempt(MobileSessions.randomValue(), MobileSessions.randomValue(),
                Instant.now().plusSeconds(300));
        request.getSession().setAttribute(LOGIN, attempt);
        String challenge = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(DigestUtil.sha256(attempt.verifier()));
        URI authorize = UriComponentsBuilder.fromUri(properties.h5Origin())
            .path(request.getContextPath() + "/oauth2/authorize")
            .queryParam(OAuth2ParameterNames.RESPONSE_TYPE, "code")
            .queryParam(OAuth2ParameterNames.CLIENT_ID, SecurityConstants.MOBILE_H5_CLIENT)
            .queryParam(OAuth2ParameterNames.SCOPE, "server")
            .queryParam(OAuth2ParameterNames.REDIRECT_URI, properties.callback(request.getContextPath()))
            .queryParam(OAuth2ParameterNames.STATE, attempt.state())
            .queryParam(PkceParameterNames.CODE_CHALLENGE, challenge)
            .queryParam(PkceParameterNames.CODE_CHALLENGE_METHOD, "S256")
            .build()
            .encode()
            .toUri();
        return redirect(authorize).build();
    }

    @GetMapping("/h5/callback")
    ResponseEntity<Void> callback(@RequestParam(required = false) String code,
            @RequestParam(required = false) String state, HttpServletRequest request) {
        LoginAttempt attempt = consumeAttempt(request.getSession(false), state);
        if (attempt == null || !validCredential(code)) {
            return redirect(URI.create(H5_HOME + "?login=failed")).build();
        }
        String id;
        try {
            id = sessions.startH5(code, attempt.verifier(), properties.callback(request.getContextPath()));
        }
        catch (OAuth2AuthenticationException exception) {
            return redirect(URI.create(H5_HOME + "?login=failed")).build();
        }
        sessions.endH5(MobileH5SessionTokenResolver.sessionId(request));
        invalidateLoginSession(request);
        return redirect(URI.create(H5_HOME))
            .header(HttpHeaders.SET_COOKIE, cookie(request, id, MobileAuthProperties.SESSION_LIFETIME))
            .build();
    }

    @PostMapping("/h5/logout")
    ResponseEntity<R<Boolean>> logoutH5(HttpServletRequest request) {
        if (!h5.accepts(request)) {
            return failure(HttpStatus.FORBIDDEN, "请求来源校验失败");
        }
        sessions.endH5(MobileH5SessionTokenResolver.sessionId(request));
        invalidateLoginSession(request);
        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .header(HttpHeaders.SET_COOKIE, cookie(request, "", Duration.ZERO))
            .body(R.ok(true));
    }

    @PostMapping("/weixin/login")
    ResponseEntity<R<MobileSessions.MiniTokens>> loginWeixin(@RequestBody WeixinLogin body) {
        if (!validCredential(body.code())) {
            return failure(HttpStatus.BAD_REQUEST, "微信手机号凭证无效，请重新授权");
        }
        try {
            return success(sessions.startMini(body.code()));
        }
        catch (OAuth2AuthenticationException exception) {
            return switch (exception.getError().getErrorCode()) {
                case OAuth2ErrorCodesExpand.USERNAME_NOT_FOUND ->
                    failure(HttpStatus.UNAUTHORIZED, "授权手机号未绑定 Pig 账号，请联系管理员");
                case OAuth2ErrorCodes.SERVER_ERROR, OAuth2ErrorCodes.INVALID_CLIENT ->
                    failure(HttpStatus.BAD_GATEWAY, "微信登录暂不可用，请稍后重试");
                default -> failure(HttpStatus.UNAUTHORIZED, "微信登录失败，请重新授权或联系管理员");
            };
        }
    }

    @PostMapping("/weixin/refresh")
    ResponseEntity<R<MobileSessions.MiniTokens>> refreshWeixin(@RequestBody WeixinSession body) {
        MobileSessions.MiniTokens tokens = sessions.refreshMini(body.refreshToken());
        return tokens == null ? failure(HttpStatus.UNAUTHORIZED, "登录已过期，请重新登录") : success(tokens);
    }

    @PostMapping("/weixin/logout")
    ResponseEntity<R<Boolean>> logoutWeixin(@RequestBody WeixinSession body) {
        sessions.endMini(body.refreshToken());
        return success(true);
    }

    private static LoginAttempt consumeAttempt(HttpSession session, String state) {
        if (session == null || !StringUtils.hasText(state)) {
            return null;
        }
        synchronized (session) {
            if (!(session.getAttribute(LOGIN) instanceof LoginAttempt attempt) || !attempt.state().equals(state)) {
                return null;
            }
            session.removeAttribute(LOGIN);
            return attempt.expiresAt().isAfter(Instant.now()) ? attempt : null;
        }
    }

    private static void invalidateLoginSession(HttpServletRequest request) {
        HttpSession loginSession = request.getSession(false);
        if (loginSession != null) {
            loginSession.invalidate();
        }
    }

    private static String cookie(HttpServletRequest request, String value, Duration age) {
        return ResponseCookie.from(MobileH5SessionTokenResolver.COOKIE, value)
            .httpOnly(true)
            .secure(true)
            .sameSite("Lax")
            .path(request.getContextPath() + "/")
            .maxAge(age)
            .build()
            .toString();
    }

    private static boolean validCredential(String value) {
        return StringUtils.hasText(value) && value.length() <= 512;
    }

    private static ResponseEntity.BodyBuilder redirect(URI location) {
        return ResponseEntity.status(HttpStatus.SEE_OTHER)
            .location(location)
            .cacheControl(CacheControl.noStore())
            .header("Referrer-Policy", "no-referrer");
    }

    private static <T> ResponseEntity<R<T>> success(T payload) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(R.ok(payload));
    }

    private static <T> ResponseEntity<R<T>> failure(HttpStatus status, String message) {
        return ResponseEntity.status(status).cacheControl(CacheControl.noStore()).body(R.failed(message));
    }

    record WeixinLogin(String code) {
    }

    record WeixinSession(String refreshToken) {
    }

    private record LoginAttempt(String state, String verifier, Instant expiresAt) implements Serializable {
    }

}
