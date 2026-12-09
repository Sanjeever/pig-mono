package com.pig4cloud.pig.auth.mobile;

import com.pig4cloud.pig.admin.api.service.SocialUserLookup;
import com.pig4cloud.pig.common.core.constant.SecurityConstants;
import com.pig4cloud.pig.common.security.service.PigDefaultUserDetailsServiceImpl;
import com.pig4cloud.pig.common.security.service.PigMobileUserDetailServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "pig.mobile-auth", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(MobileAuthProperties.class)
class MobileAuthConfiguration {

    @Bean
    RegisteredClient mobileH5Client(MobileAuthProperties properties,
            @Value("${server.servlet.context-path:}") String contextPath) {
        return mobileClient(SecurityConstants.MOBILE_H5_CLIENT, properties.getH5ClientSecret())
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .redirectUri(properties.callback(contextPath))
            .clientSettings(ClientSettings.builder().requireProofKey(true).build())
            .build();
    }

    @Bean
    RegisteredClient mobileWeixinClient(MobileAuthProperties properties) {
        return mobileClient(SecurityConstants.MOBILE_WEIXIN_CLIENT, properties.getWeixinClientSecret())
            .authorizationGrantType(new AuthorizationGrantType(SecurityConstants.GRANT_MOBILE))
            .build();
    }

    @Bean
    PigMobileUserDetailServiceImpl mobileWeixinUsers(PigDefaultUserDetailsServiceImpl defaultUsers,
            SocialUserLookup socialUsers) {
        return new MobileWeixinUserDetailsService(defaultUsers, socialUsers);
    }

    private RegisteredClient.Builder mobileClient(String id, String secret) {
        return RegisteredClient.withId(id)
            .clientId(id)
            .clientSecret(SecurityConstants.NOOP + secret)
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
            .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
            .scope("server")
            .tokenSettings(TokenSettings.builder()
                .accessTokenFormat(OAuth2TokenFormat.REFERENCE)
                .accessTokenTimeToLive(MobileAuthProperties.ACCESS_LIFETIME)
                .refreshTokenTimeToLive(MobileAuthProperties.SESSION_LIFETIME)
                .reuseRefreshTokens(false)
                .build());
    }

}
