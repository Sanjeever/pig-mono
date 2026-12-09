package com.pig4cloud.pig.auth.mobile;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MobileAuthControllerTests {

    private final MobileAuthProperties properties = new MobileAuthProperties(URI.create("https://mobile.example.test"),
            "h5-secret-for-tests-only-0123456789", "mp-secret-for-tests-only-0123456789");

    private final MobileSessions sessions = mock(MobileSessions.class);

    private final MobileH5SessionTokenResolver resolver = new MobileH5SessionTokenResolver(properties, sessions);

    private final MobileAuthController controller = new MobileAuthController(properties, sessions, resolver);

    @Test
    void callbackRejectsMismatchedStateAndSetsAServerSessionCookieForTheMatchingState() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin/mobile-auth/h5/login");
        request.setContextPath("/admin");
        URI redirect = controller.loginH5(request).getHeaders().getLocation();
        MultiValueMap<String, String> parameters = UriComponentsBuilder.fromUri(redirect).build().getQueryParams();
        assertThat(parameters.getFirst("code_challenge_method")).isEqualTo("S256");
        assertThat(controller.callback("code", "wrong-state", request).getHeaders().getLocation().getQuery())
            .isEqualTo("login=failed");
        verifyNoInteractions(sessions);

        when(sessions.startH5(eq("code"), anyString(), eq(properties.callback("/admin")))).thenReturn("session-id");
        ResponseEntity<Void> result = controller.callback("code", parameters.getFirst("state"), request);
        assertThat(result.getHeaders().getLocation()).hasToString("/mobile/");
        assertThat(result.getHeaders().getFirst(HttpHeaders.SET_COOKIE)).contains("pig_mobile_h5=session-id",
                "HttpOnly", "Secure", "SameSite=Lax");
        assertThat(request.getSession(false)).isNull();
    }

    @Test
    void cookieBasedWritesRequireTheConfiguredOriginAndRequestHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/admin/mobile-auth/h5/logout");
        request.setContextPath("/admin");
        request.setCookies(new Cookie(MobileH5SessionTokenResolver.COOKIE, "session-id"));
        request.addHeader(MobileH5SessionTokenResolver.HEADER, "1");
        request.addHeader(HttpHeaders.ORIGIN, "https://other.example.test");
        assertThat(controller.logoutH5(request).getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        verifyNoInteractions(sessions);

        request.removeHeader(HttpHeaders.ORIGIN);
        request.addHeader(HttpHeaders.ORIGIN, properties.getH5Origin().toString());
        assertThat(controller.logoutH5(request).getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(sessions).endH5("session-id");
    }

}
