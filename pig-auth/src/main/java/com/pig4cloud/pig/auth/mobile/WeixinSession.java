package com.pig4cloud.pig.auth.mobile;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
final class WeixinSession {

    private final String refreshToken;

    @JsonCreator
    WeixinSession(@JsonProperty("refreshToken") String refreshToken) {
        this.refreshToken = refreshToken;
    }

}
