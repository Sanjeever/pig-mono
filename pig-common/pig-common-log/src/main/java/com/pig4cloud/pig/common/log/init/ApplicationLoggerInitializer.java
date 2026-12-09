package com.pig4cloud.pig.common.log.init;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;

/**
 * @author lengleng
 * @date 2019-05-22
 * <p>
 * 根据应用名和日志目录设置日志文件
 */
public class ApplicationLoggerInitializer implements EnvironmentPostProcessor, Ordered {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String appName = environment.getProperty("spring.application.name");
        String logBase = environment.getProperty("LOGGING_PATH", "logs");

        System.setProperty("logging.file.name", String.format("%s/%s/debug.log", logBase, appName));
        // 避免各种依赖的地方组件造成 BeanPostProcessorChecker 警告
        System.setProperty("logging.level.org.springframework.context.support.PostProcessorRegistrationDelegate",
                "ERROR");
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

}
