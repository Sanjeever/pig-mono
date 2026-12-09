package com.pig4cloud.pig.auth.mobile;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

@Component("pigH5SessionTokenResolver")
@ConditionalOnProperty(prefix = "pig.mobile-auth", name = "enabled", havingValue = "true")
class MobileH5SessionTokenResolver implements BearerTokenResolver {

    static final String COOKIE = "pig_mobile_h5";

    static final String HEADER = "X-Pig-H5";

    private final MobileAuthProperties properties;

    private final MobileSessions sessions;

    MobileH5SessionTokenResolver(MobileAuthProperties properties, MobileSessions sessions) {
        this.properties = properties;
        this.sessions = sessions;
    }

    @Override
    public String resolve(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith("/mobile-auth/") || !accepts(request)) {
            return null;
        }
        return sessions.resolveH5(sessionId(request));
    }

    boolean accepts(HttpServletRequest request) {
        if (!"1".equals(request.getHeader(HEADER))) {
            return false;
        }
        boolean read = "GET".equals(request.getMethod()) || "HEAD".equals(request.getMethod());
        String origin = request.getHeader(HttpHeaders.ORIGIN);
        return (read && origin == null) || properties.getH5Origin().toString().equals(origin);
    }

    static String sessionId(HttpServletRequest request) {
        Cookie cookie = WebUtils.getCookie(request, COOKIE);
        return cookie == null ? null : cookie.getValue();
    }

}
