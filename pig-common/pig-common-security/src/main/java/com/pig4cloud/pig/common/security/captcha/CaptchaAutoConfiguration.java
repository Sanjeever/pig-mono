package com.pig4cloud.pig.common.security.captcha;

import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * 验证码自动配置。
 *
 * @author lengleng
 * @date 2026-05-20
 */
@AutoConfigureAfter(name = "com.pig4cloud.pig.common.data.cache.RedisTemplateConfiguration")
@ConditionalOnBean(RedisTemplate.class)
@Configuration(proxyBeanMethods = false)
public class CaptchaAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    CaptchaValidator captchaValidator(RedisTemplate<String, Object> redisTemplate) {
        return new CaptchaValidator(redisTemplate);
    }

}
