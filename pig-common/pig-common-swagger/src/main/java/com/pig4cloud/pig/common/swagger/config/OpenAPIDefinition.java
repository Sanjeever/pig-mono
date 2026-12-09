/*
 *    Copyright (c) 2018-2026, lengleng All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: lengleng (wangiegie@gmail.com)
 */
package com.pig4cloud.pig.common.swagger.config;

import com.pig4cloud.pig.common.swagger.support.SwaggerProperties;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.Scopes;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;

/**
 * Spring MVC 接口文档配置。
 *
 * @author lengleng
 */
@ConditionalOnProperty(name = "swagger.enabled", matchIfMissing = true)
public class OpenAPIDefinition {

    @Bean
    @Primary
    public OpenAPI pigOpenApi(SwaggerProperties properties) {
        OAuthFlow password = new OAuthFlow().tokenUrl(properties.getTokenUrl())
            .scopes(new Scopes().addString(properties.getScope(), properties.getScope()));
        SecurityScheme oauth = new SecurityScheme().type(SecurityScheme.Type.OAUTH2)
            .flows(new OAuthFlows().password(password));

        SpringDocUtils.getConfig().addSimpleTypesForParameterObject(Class.class);
        return new OpenAPI().info(new Info().title(properties.getTitle()))
            .schemaRequirement(HttpHeaders.AUTHORIZATION, oauth);
    }

}
