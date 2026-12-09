package com.pig4cloud.pig.auth.mobile;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.Assert;

import java.net.URI;
import java.time.Duration;
import java.util.Set;

@ConfigurationProperties("pig.mobile-auth")
record MobileAuthProperties(URI h5Origin, String h5ClientSecret, String weixinClientSecret) {

    static final Duration ACCESS_LIFETIME = Duration.ofMinutes(30);

    static final Duration SESSION_LIFETIME = Duration.ofDays(7);

    static final String H5_CALLBACK = "/mobile-auth/h5/callback";

    MobileAuthProperties {
        Assert.notNull(h5Origin, "pig.mobile-auth.h5-origin is required");
        Assert.hasText(h5Origin.getHost(), "pig.mobile-auth.h5-origin must include a host");
        Assert.isTrue(
                h5Origin.getRawPath().isEmpty() && h5Origin.getRawQuery() == null && h5Origin.getRawFragment() == null
                        && h5Origin.getRawUserInfo() == null,
                "pig.mobile-auth.h5-origin must be an origin without a path");
        Assert.isTrue(
                "https".equals(h5Origin.getScheme()) || ("http".equals(h5Origin.getScheme())
                        && Set.of("localhost", "127.0.0.1").contains(h5Origin.getHost())),
                "pig.mobile-auth.h5-origin must use HTTPS outside localhost");
        Assert.isTrue(h5ClientSecret != null && h5ClientSecret.matches("[A-Za-z0-9_-]{32,}"),
                "pig.mobile-auth.h5-client-secret must be at least 32 base64url characters");
        Assert.isTrue(
                weixinClientSecret != null && weixinClientSecret.matches("[A-Za-z0-9_-]{32,}")
                        && !weixinClientSecret.equals(h5ClientSecret),
                "pig.mobile-auth.weixin-client-secret must be a distinct secret of at least 32 base64url characters");
    }

    String callback(String contextPath) {
        return h5Origin + contextPath + H5_CALLBACK;
    }

}
