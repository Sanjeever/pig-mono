package com.pig4cloud.pig.auth.mobile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.pig4cloud.pig.common.core.jackson.PigLongModule;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

import java.net.URI;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class MobileAuthPersistenceTests {

    private final ObjectMapper json = JsonMapper.builder().addModule(new PigLongModule()).build();

    @Test
    void readsAndWritesTheExistingRedisSessionFormat() throws Exception {
        String stored = """
                {
                  "id": "session-id",
                  "miniProgram": true,
                  "accessToken": "access-token",
                  "refreshToken": "refresh-token",
                  "accessExpiresAt": "1800000000",
                  "expiresAt": "1800003600"
                }
                """;

        MobileSession session = json.readValue(stored, MobileSession.class);
        assertThat(session.isMiniProgram()).isTrue();
        assertThat(session.getAccessExpiresAt()).isEqualTo(1_800_000_000L);
        assertThat(session.getExpiresAt()).isEqualTo(1_800_003_600L);
        assertThat(json.readTree(json.writeValueAsString(session))).isEqualTo(json.readTree(stored));
    }

    @Test
    void preservesWeixinJsonProperties() throws Exception {
        WeixinLogin login = json.readValue("""
                {"code":"phone-code"}
                """, WeixinLogin.class);
        WeixinSession session = json.readValue("""
                {"refreshToken":"refresh-token"}
                """, WeixinSession.class);
        assertThat(login.getCode()).isEqualTo("phone-code");
        assertThat(session.getRefreshToken()).isEqualTo("refresh-token");
        assertThat(json.readTree(json.writeValueAsString(new MiniTokens("access-token", session.getRefreshToken()))))
            .isEqualTo(json.readTree("""
                    {"accessToken":"access-token","refreshToken":"refresh-token"}
                    """));
    }

    @Test
    void bindsMobileAuthPropertiesThroughTheConstructor() {
        MapConfigurationPropertySource source = new MapConfigurationPropertySource(
                Map.of("pig.mobile-auth.h5-origin", "https://mobile.example.test", "pig.mobile-auth.h5-client-secret",
                        "h5-secret-for-tests-only-0123456789", "pig.mobile-auth.weixin-client-secret",
                        "mp-secret-for-tests-only-0123456789"));

        MobileAuthProperties properties = new Binder(source)
            .bind("pig.mobile-auth", Bindable.of(MobileAuthProperties.class))
            .get();
        assertThat(properties.getH5Origin()).isEqualTo(URI.create("https://mobile.example.test"));
        assertThat(properties.getH5ClientSecret()).isEqualTo("h5-secret-for-tests-only-0123456789");
        assertThat(properties.getWeixinClientSecret()).isEqualTo("mp-secret-for-tests-only-0123456789");
    }

}
