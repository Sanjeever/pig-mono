package com.pig4cloud.pig.admin.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * 短信发送
 *
 * @author lengleng
 * @date 2024/7/18
 */
@FieldNameConstants
public class MessageSmsDTO {

    /**
     * 手机号列表
     */
    @NotNull
    @Getter
    @Setter
    private List<String> mobiles;

    /**
     * 业务标识
     */
    @Getter
    @Setter
    private String bizCode;

    /**
     * 模板参数
     */
    @Getter
    @Setter
    private LinkedHashMap<String, String> params;

    /**
     * 图形验证码类型
     */
    @Getter
    @Setter
    private String captchaType;

    /**
     * 图形验证码凭据
     */
    @Getter
    @Setter
    private String captchaVerification;

    /**
     * ext 参数
     */
    private String extParams;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 模板 ID
     */
    private String templateId;

    public static MessageSmsBuilder builder() {
        return new MessageSmsBuilder();
    }

}
