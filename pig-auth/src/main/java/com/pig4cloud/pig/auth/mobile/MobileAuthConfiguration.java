package com.pig4cloud.pig.auth.mobile;

import com.pig4cloud.pig.admin.api.service.SocialUserLookup;
import com.pig4cloud.pig.common.core.constant.SecurityConstants;
import com.pig4cloud.pig.common.core.constant.enums.LoginTypeEnum;
import com.pig4cloud.pig.common.security.service.PigDefaultUserDetailsServiceImpl;
import com.pig4cloud.pig.common.security.service.PigMobileUserDetailServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

import java.util.Optional;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "pig.mobile-auth", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(MobileAuthProperties.class)
class MobileAuthConfiguration {

    @Bean
    RegisteredClient mobileH5Client(MobileAuthProperties properties,
            @Value("${server.servlet.context-path:}") String contextPath) {
        return mobileClient(SecurityConstants.MOBILE_H5_CLIENT, properties.h5ClientSecret())
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .redirectUri(properties.callback(contextPath))
            .clientSettings(ClientSettings.builder().requireProofKey(true).build())
            .build();
    }

    @Bean
    RegisteredClient mobileWeixinClient(MobileAuthProperties properties) {
        return mobileClient(SecurityConstants.MOBILE_WEIXIN_CLIENT, properties.weixinClientSecret())
            .authorizationGrantType(new AuthorizationGrantType(SecurityConstants.GRANT_MOBILE))
            .build();
    }

    @Bean
    PigMobileUserDetailServiceImpl mobileWeixinUsers(PigDefaultUserDetailsServiceImpl defaultUsers,
            SocialUserLookup socialUsers) {
        return new PigMobileUserDetailServiceImpl(defaultUsers, socialUsers) {
            @Override
            public boolean support(String clientId, String grantType) {
                return SecurityConstants.MOBILE_WEIXIN_CLIENT.equals(clientId)
                        && SecurityConstants.GRANT_MOBILE.equals(grantType);
            }

            @Override
            public int getOrder() {
                return 1;
            }

            @Override
            public UserDetails loadUserByUsername(String login) {
                String prefix = LoginTypeEnum.MINI_APP.getType() + "@";
                if (!login.startsWith(prefix) || login.length() == prefix.length()) {
                    throw new UsernameNotFoundException("微信手机号凭证无效");
                }
                return getUserDetails(
                        Optional.ofNullable(socialUsers.getExistingMiniAppUser(login.substring(prefix.length()))));
            }
        };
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
