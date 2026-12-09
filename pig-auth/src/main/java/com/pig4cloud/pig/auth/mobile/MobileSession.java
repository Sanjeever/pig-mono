package com.pig4cloud.pig.auth.mobile;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
final class MobileSession {

    private final String id;

    private final boolean miniProgram;

    private final String accessToken;

    private final String refreshToken;

    private final long accessExpiresAt;

    private final long expiresAt;

    @JsonCreator
    MobileSession(@JsonProperty("id") String id, @JsonProperty("miniProgram") boolean miniProgram,
            @JsonProperty("accessToken") String accessToken, @JsonProperty("refreshToken") String refreshToken,
            @JsonProperty("accessExpiresAt") long accessExpiresAt, @JsonProperty("expiresAt") long expiresAt) {
        this.id = id;
        this.miniProgram = miniProgram;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.accessExpiresAt = accessExpiresAt;
        this.expiresAt = expiresAt;
    }

    String miniCredential() {
        return id + "." + refreshToken;
    }

    MiniTokens miniTokens() {
        return new MiniTokens(accessToken, miniCredential());
    }

}
