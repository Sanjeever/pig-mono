package com.pig4cloud.pig.auth.mobile;

import com.pig4cloud.pig.auth.support.sms.OAuth2ResourceOwnerSmsAuthenticationProvider;
import com.pig4cloud.pig.auth.support.sms.OAuth2ResourceOwnerSmsAuthenticationToken;
import com.pig4cloud.pig.common.core.constant.SecurityConstants;
import com.pig4cloud.pig.common.core.constant.enums.LoginTypeEnum;
import com.pig4cloud.pig.common.security.service.PigMobileUserDetailServiceImpl;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.AccountStatusUserDetailsChecker;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.core.endpoint.PkceParameterNames;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.authentication.ClientSecretAuthenticationProvider;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeAuthenticationProvider;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2RefreshTokenAuthenticationProvider;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2RefreshTokenAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.context.AuthorizationServerContext;
import org.springframework.security.oauth2.server.authorization.context.AuthorizationServerContextHolder;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

@Service
@ConditionalOnProperty(prefix = "pig.mobile-auth", name = "enabled", havingValue = "true")
class MobileTokenService {

    private final MobileAuthProperties properties;

    private final OAuth2AuthorizationService authorizations;

    private final ClientSecretAuthenticationProvider clients;

    private final OAuth2AuthorizationCodeAuthenticationProvider codes;

    private final OAuth2RefreshTokenAuthenticationProvider refreshTokens;

    private final OAuth2ResourceOwnerSmsAuthenticationProvider weixin;

    private final AuthorizationServerContext authorizationContext = new AuthorizationServerContext() {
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
    };

    MobileTokenService(MobileAuthProperties properties, RegisteredClientRepository registeredClients,
            OAuth2AuthorizationService authorizations, OAuth2TokenGenerator<? extends OAuth2Token> generator,
            @Qualifier("mobileWeixinUsers") PigMobileUserDetailServiceImpl users) {
        this.properties = properties;
        this.authorizations = authorizations;
        this.clients = new ClientSecretAuthenticationProvider(registeredClients, authorizations);
        this.codes = new OAuth2AuthorizationCodeAuthenticationProvider(authorizations, generator);
        this.refreshTokens = new OAuth2RefreshTokenAuthenticationProvider(authorizations, generator);
        AccountStatusUserDetailsChecker status = new AccountStatusUserDetailsChecker();
        this.weixin = new OAuth2ResourceOwnerSmsAuthenticationProvider(authentication -> {
            UserDetails user = users.loadUserByUsername(authentication.getName());
            status.check(user);
            return UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities());
        }, authorizations, generator);
    }

    OAuth2AccessTokenAuthenticationToken exchangeH5(String code, String verifier, String redirectUri) {
        Map<String, Object> parameters = Map.of(OAuth2ParameterNames.GRANT_TYPE,
                AuthorizationGrantType.AUTHORIZATION_CODE.getValue(), OAuth2ParameterNames.CODE, code,
                PkceParameterNames.CODE_VERIFIER, verifier);
        OAuth2ClientAuthenticationToken client = authenticateClient(false, parameters);
        return issue(() -> (OAuth2AccessTokenAuthenticationToken) codes
            .authenticate(new OAuth2AuthorizationCodeAuthenticationToken(code, client, redirectUri, parameters)));
    }

    OAuth2AccessTokenAuthenticationToken loginWeixin(String code) {
        OAuth2ClientAuthenticationToken client = authenticateClient(true, Map.of());
        return issue(() -> (OAuth2AccessTokenAuthenticationToken) weixin
            .authenticate(new OAuth2ResourceOwnerSmsAuthenticationToken(
                    new AuthorizationGrantType(SecurityConstants.GRANT_MOBILE), client, Set.of("server"),
                    Map.of(SecurityConstants.SMS_PARAMETER_NAME, LoginTypeEnum.MINI_APP.getType() + "@" + code))));
    }

    OAuth2AccessTokenAuthenticationToken refresh(boolean miniProgram, String refreshToken, Duration remaining) {
        OAuth2ClientAuthenticationToken client = authenticateClient(miniProgram, Map.of());
        RegisteredClient registration = client.getRegisteredClient();
        TokenSettings settings = TokenSettings.withSettings(registration.getTokenSettings().getSettings())
            .accessTokenTimeToLive(remaining.compareTo(MobileAuthProperties.ACCESS_LIFETIME) < 0 ? remaining
                    : MobileAuthProperties.ACCESS_LIFETIME)
            .refreshTokenTimeToLive(remaining)
            .build();
        OAuth2ClientAuthenticationToken sessionClient = new OAuth2ClientAuthenticationToken(
                RegisteredClient.from(registration).tokenSettings(settings).build(),
                client.getClientAuthenticationMethod(), null);
        return issue(() -> (OAuth2AccessTokenAuthenticationToken) refreshTokens
            .authenticate(new OAuth2RefreshTokenAuthenticationToken(refreshToken, sessionClient, Set.of(), Map.of())));
    }

    void revoke(String refreshToken) {
        OAuth2Authorization authorization = authorizations.findByToken(refreshToken, OAuth2TokenType.REFRESH_TOKEN);
        if (authorization != null) {
            authorizations.remove(authorization);
        }
    }

    private OAuth2ClientAuthenticationToken authenticateClient(boolean miniProgram, Map<String, Object> parameters) {
        String id = miniProgram ? SecurityConstants.MOBILE_WEIXIN_CLIENT : SecurityConstants.MOBILE_H5_CLIENT;
        String secret = miniProgram ? properties.weixinClientSecret() : properties.h5ClientSecret();
        return (OAuth2ClientAuthenticationToken) clients.authenticate(new OAuth2ClientAuthenticationToken(id,
                ClientAuthenticationMethod.CLIENT_SECRET_BASIC, secret, parameters));
    }

    private OAuth2AccessTokenAuthenticationToken issue(Supplier<OAuth2AccessTokenAuthenticationToken> operation) {
        AuthorizationServerContext previous = AuthorizationServerContextHolder.getContext();
        AuthorizationServerContextHolder.setContext(authorizationContext);
        try {
            return operation.get();
        }
        finally {
            if (previous == null) {
                AuthorizationServerContextHolder.resetContext();
            }
            else {
                AuthorizationServerContextHolder.setContext(previous);
            }
        }
    }

}
