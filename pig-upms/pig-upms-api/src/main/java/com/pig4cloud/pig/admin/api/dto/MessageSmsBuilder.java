package com.pig4cloud.pig.admin.api.dto;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public final class MessageSmsBuilder {

    private final MessageSmsDTO dto = new MessageSmsDTO();

    public MessageSmsBuilder() {
        dto.setMobiles(new ArrayList<>());
        dto.setBizCode("DEFAULT_CODE");
        dto.setParams(new LinkedHashMap<>());
    }

    public MessageSmsBuilder mobile(String mobile) {
        dto.getMobiles().add(mobile);
        return this;
    }

    public MessageSmsBuilder biz(String bizCode) {
        dto.setBizCode(bizCode);
        return this;
    }

    public MessageSmsBuilder param(String key, String value) {
        dto.getParams().put(key, value);
        return this;
    }

    public MessageSmsBuilder param(String value) {
        return param("code", value);
    }

    public MessageSmsDTO build() {
        return dto;
    }

}
