/*
 *    Copyright (c) 2018-2025, lengleng All rights reserved.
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

package com.pig4cloud.pig.common.datasource.config;

import com.baomidou.dynamic.datasource.provider.DynamicDataSourceProvider;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.util.Map;

import static com.pig4cloud.pig.common.datasource.support.DataSourceConstants.DS_MASTER;

/**
 * @author lengleng
 * @date 2025/1/14
 * <p>
 * 使用 Spring Boot 数据源配置创建主连接池。
 */
public class MasterDataSourceProvider implements DynamicDataSourceProvider {

    private final DataSourceProperties properties;

    private final Environment environment;

    public MasterDataSourceProvider(DataSourceProperties properties, Environment environment) {
        this.properties = properties;
        this.environment = environment;
    }

    /**
     * 加载所有数据源
     * @return 所有数据源，key为数据源名称
     */
    @Override
    public Map<String, DataSource> loadDataSources() {
        HikariDataSource dataSource = properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
        if (StringUtils.hasText(properties.getName())) {
            dataSource.setPoolName(properties.getName());
        }
        Binder.get(environment).bind("spring.datasource.hikari", Bindable.ofInstance(dataSource));
        return Map.of(DS_MASTER, dataSource);
    }

}
