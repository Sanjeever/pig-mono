package com.pig4cloud.pig.auth.mobile;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
final class WeixinLogin {

    private final String code;

    @JsonCreator
    WeixinLogin(@JsonProperty("code") String code) {
        this.code = code;
    }

}
