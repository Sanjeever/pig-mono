package com.pig4cloud.pig.auth.mobile;

import com.pig4cloud.pig.common.core.constant.SecurityConstants;
import org.springframework.security.oauth2.server.authorization.context.AuthorizationServerContext;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;

final class MobileAuthorizationServerContext implements AuthorizationServerContext {

    private final AuthorizationServerSettings settings = AuthorizationServerSettings.builder()
        .issuer(SecurityConstants.PIG_LICENSE)
        .build();

    @Override
    public String getIssuer() {
        return settings.getIssuer();
    }

    @Override
    public AuthorizationServerSettings getAuthorizationServerSettings() {
        return settings;
    }

}
