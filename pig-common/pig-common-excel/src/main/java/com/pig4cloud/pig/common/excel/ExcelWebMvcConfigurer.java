package com.pig4cloud.pig.common.excel;

import com.pig4cloud.pig.common.excel.aop.RequestExcelArgumentResolver;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

final class ExcelWebMvcConfigurer implements WebMvcConfigurer {

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new RequestExcelArgumentResolver());
    }

}
