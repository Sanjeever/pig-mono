package com.pig4cloud.pig.auth.mobile;

import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.pig4cloud.pig.admin.api.service.SocialUserLookup;
import com.pig4cloud.pig.auth.support.CustomeOAuth2AccessTokenGenerator;
import com.pig4cloud.pig.common.core.constant.SecurityConstants;
import com.pig4cloud.pig.common.security.service.PigDefaultUserDetailsServiceImpl;
import com.pig4cloud.pig.common.security.service.PigMobileUserDetailServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.oauth2.core.endpoint.PkceParameterNames;
import org.springframework.security.oauth2.server.authorization.InMemoryOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationCode;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.token.DelegatingOAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2RefreshTokenGenerator;

import java.net.URI;
import java.security.Principal;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MobileTokenServiceTests {

    private final MobileAuthProperties properties = new MobileAuthProperties(URI.create("https://mobile.example.test"),
            "h5-secret-for-tests-only-0123456789", "mp-secret-for-tests-only-0123456789");

    private final MobileAuthConfiguration configuration = new MobileAuthConfiguration();

    private final InMemoryOAuth2AuthorizationService authorizations = new InMemoryOAuth2AuthorizationService();

    private final PigMobileUserDetailServiceImpl weixinUsers = mock(PigMobileUserDetailServiceImpl.class);

    private MobileTokenService tokens;

    @BeforeEach
    void createTokenService() {
        try (MockedStatic<SpringUtil> spring = mockStatic(SpringUtil.class)) {
            spring.when(() -> SpringUtil.getBean("securityMessageSource")).thenReturn(new StaticMessageSource());
            tokens = new MobileTokenService(properties,
                    new InMemoryRegisteredClientRepository(configuration.mobileH5Client(properties, "/admin"),
                            configuration.mobileWeixinClient(properties)),
                    authorizations, new DelegatingOAuth2TokenGenerator(new CustomeOAuth2AccessTokenGenerator(),
                            new OAuth2RefreshTokenGenerator()),
                    weixinUsers);
        }
    }

    @Test
    void h5CodeRequiresItsOwnPkceVerifier() {
        RegisteredClient client = configuration.mobileH5Client(properties, "/admin");
        String verifier = MobileSessions.randomValue();
        String challenge = Base64.getUrlEncoder().withoutPadding().encodeToString(DigestUtil.sha256(verifier));
        String redirect = properties.callback("/admin");
        OAuth2AuthorizationRequest request = OAuth2AuthorizationRequest.authorizationCode()
            .authorizationUri("https://mobile.example.test/authorize")
            .clientId(client.getClientId())
            .scopes(Set.of("server"))
            .redirectUri(redirect)
            .additionalParameters(Map.of(PkceParameterNames.CODE_CHALLENGE, challenge,
                    PkceParameterNames.CODE_CHALLENGE_METHOD, "S256"))
            .build();
        UsernamePasswordAuthenticationToken user = UsernamePasswordAuthenticationToken.authenticated("alice", null,
                Set.of());
        OAuth2AuthorizationCode code = new OAuth2AuthorizationCode("authorization-code", Instant.now(),
                Instant.now().plusSeconds(300));
        authorizations.save(OAuth2Authorization.withRegisteredClient(client)
            .principalName(user.getName())
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .authorizedScopes(Set.of("server"))
            .attribute(OAuth2AuthorizationRequest.class.getName(), request)
            .attribute(Principal.class.getName(), user)
            .token(code)
            .build());

        assertThatThrownBy(() -> tokens.exchangeH5(code.getTokenValue(), MobileSessions.randomValue(), redirect))
            .isInstanceOf(OAuth2AuthenticationException.class);
        OAuth2AccessTokenAuthenticationToken result = tokens.exchangeH5(code.getTokenValue(), verifier, redirect);
        assertThat(result.getRefreshToken()).isNotNull();
        assertThat(authorizations.findByToken(result.getAccessToken().getTokenValue(), OAuth2TokenType.ACCESS_TOKEN)
            .getPrincipalName()).isEqualTo("alice");
    }

    @Test
    void weixinRefreshRotatesTheCredentialAndHonorsTheRemainingSessionTime() {
        when(weixinUsers.loadUserByUsername("MINI@phone-code"))
            .thenReturn(User.withUsername("alice").password("unused").roles("USER").build());
        OAuth2AccessTokenAuthenticationToken initial = tokens.loginWeixin("phone-code");
        OAuth2AccessTokenAuthenticationToken renewed = tokens.refresh(true, initial.getRefreshToken().getTokenValue(),
                Duration.ofMinutes(10));

        assertThat(renewed.getRefreshToken()).isNotEqualTo(initial.getRefreshToken());
        assertThat(Duration.between(renewed.getAccessToken().getIssuedAt(), renewed.getAccessToken().getExpiresAt()))
            .isEqualTo(Duration.ofMinutes(10));
        tokens.revoke(renewed.getRefreshToken().getTokenValue());
        assertThatThrownBy(
                () -> tokens.refresh(true, renewed.getRefreshToken().getTokenValue(), Duration.ofMinutes(10)))
            .isInstanceOf(OAuth2AuthenticationException.class);
    }

    @Test
    void weixinClientLooksUpExistingUsersThroughPhoneAuthorization() {
        SocialUserLookup lookup = mock(SocialUserLookup.class);
        when(lookup.getExistingMiniAppUser("phone-code")).thenThrow(new IllegalStateException("lookup reached"));
        PigMobileUserDetailServiceImpl users = configuration
            .mobileWeixinUsers(mock(PigDefaultUserDetailsServiceImpl.class), lookup);

        assertThat(users.support(SecurityConstants.MOBILE_WEIXIN_CLIENT, SecurityConstants.GRANT_MOBILE)).isTrue();
        assertThatThrownBy(() -> users.loadUserByUsername("MINI@phone-code")).hasMessage("lookup reached");
        assertThatThrownBy(() -> users.loadUserByUsername("SMS@phone-code")).hasMessage("微信手机号凭证无效");
        verify(lookup).getExistingMiniAppUser("phone-code");
    }

}
