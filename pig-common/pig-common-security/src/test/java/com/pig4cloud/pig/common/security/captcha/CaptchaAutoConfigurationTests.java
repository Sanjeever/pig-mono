package com.pig4cloud.pig.common.security.captcha;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.redis.core.RedisTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class CaptchaAutoConfigurationTests {

    @Test
    void registersCaptchaValidatorWithRedisTemplate() {
        new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(CaptchaAutoConfiguration.class))
            .withBean(RedisTemplate.class, () -> mock(RedisTemplate.class))
            .run(context -> assertThat(context).hasSingleBean(CaptchaValidator.class));
    }

}
