package com.pig4cloud.pig.common.security.captcha;

import cn.hutool.core.util.StrUtil;
import com.pig4cloud.pig.common.core.constant.CacheConstants;
import com.pig4cloud.pig.common.core.constant.CommonConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * 数学图形验证码和短信身份验证码校验入口。
 *
 * @author lengleng
 * @date 2026-05-20
 */
@RequiredArgsConstructor
public class CaptchaValidator {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 校验验证码。
     * @param captchaType 验证码类型，取值 math
     * @param captchaVerification 验证码凭据，格式为 randomStr---code
     * @return 校验结果，失败时携带提示文案
     */
    public CaptchaResult validate(String captchaType, String captchaVerification) {
        if (StrUtil.hasBlank(captchaType, captchaVerification)) {
            return CaptchaResult.failed("验证码参数不能为空");
        }

        if (StrUtil.equalsIgnoreCase(captchaType, CommonConstants.IMAGE_CODE_MATH)) {
            return validateMath(captchaVerification);
        }

        return CaptchaResult.failed("验证码类型不支持");
    }

    private CaptchaResult validateMath(String captchaVerification) {
        String separator = CommonConstants.CAPTCHA_VERIFICATION_SEPARATOR;
        int separatorIndex = captchaVerification.indexOf(separator);
        if (separatorIndex < 0) {
            return CaptchaResult.failed("验证码参数不能为空");
        }

        return validateMath(captchaVerification.substring(0, separatorIndex),
                captchaVerification.substring(separatorIndex + separator.length()));
    }

    public CaptchaResult validateMath(String randomStr, String code) {
        if (StrUtil.hasBlank(randomStr, code)) {
            return CaptchaResult.failed("验证码参数不能为空");
        }

        return validateCachedCode(CacheConstants.IMAGE_CODE_KEY + randomStr, code);
    }

    /**
     * 校验短信身份凭据，非空参数触发原子读取并删除，匹配失败也消费验证码。
     * @param mobile 登录类型与手机号
     * @param code 短信验证码
     * @return 校验结果
     */
    public CaptchaResult validateSms(String mobile, String code) {
        if (StrUtil.hasBlank(mobile, code)) {
            return CaptchaResult.failed("验证码参数不能为空");
        }
        return validateCachedCode(CacheConstants.SMS_CODE_KEY + mobile, code);
    }

    private CaptchaResult validateCachedCode(String key, String code) {
        Object codeObj = redisTemplate.opsForValue().getAndDelete(key);
        if (codeObj == null || StrUtil.isBlank(codeObj.toString()) || !StrUtil.equals(codeObj.toString(), code)) {
            return CaptchaResult.failed("验证码错误或已过期");
        }

        return CaptchaResult.ok();
    }

}
