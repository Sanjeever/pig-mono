package com.pig4cloud.pig.common.jasypt;

import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Jasypt 4.0.4 的环境后处理器仍引用 Boot 4.2 已删除的接口。 保留上游属性解密和日志初始化逻辑，仅替换触发旧接口加载的调用。 上游修复后应移除此适配。
 * 逻辑对应上游 jasypt-spring-boot-parent-4.0.4 的
 * EnableEncryptablePropertiesBeanFactoryPostProcessor。
 */
@AutoConfiguration
public class JasyptBoot42Configuration {

    @Bean
    static BeanDefinitionRegistryPostProcessor jasyptBoot42PostProcessorReplacement() {
        return registry -> {
            String name = "enableEncryptablePropertySourcesPostProcessor";
            if (registry.containsBeanDefinition(name)
                    && name.equals(registry.getBeanDefinition(name).getFactoryMethodName())
                    && "com.ulisesbocchio.jasyptspringboot.configuration.EnableEncryptablePropertiesConfiguration"
                        .equals(registry.getBeanDefinition(name).getBeanClassName())) {
                RootBeanDefinition replacement = new RootBeanDefinition(Boot42EncryptablePostProcessor.class);
                replacement.setAutowireMode(RootBeanDefinition.AUTOWIRE_CONSTRUCTOR);
                registry.removeBeanDefinition(name);
                registry.registerBeanDefinition(name, replacement);
            }
        };
    }

}
