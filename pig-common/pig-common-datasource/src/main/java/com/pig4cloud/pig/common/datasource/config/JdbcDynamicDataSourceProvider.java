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

import com.baomidou.dynamic.datasource.creator.DataSourceProperty;
import com.baomidou.dynamic.datasource.creator.DefaultDataSourceCreator;
import com.baomidou.dynamic.datasource.provider.AbstractJdbcDataSourceProvider;
import com.pig4cloud.pig.common.core.constant.enums.YesNoEnum;
import com.pig4cloud.pig.common.datasource.support.DataSourceConstants;
import com.pig4cloud.pig.common.datasource.util.DsConfTypeEnum;
import com.pig4cloud.pig.common.datasource.util.DsTypeEnum;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.jasypt.encryption.StringEncryptor;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @author lengleng
 * @date 2020/2/6
 * <p>
 * 从数据源中获取 配置信息
 */
@Slf4j
public class JdbcDynamicDataSourceProvider extends AbstractJdbcDataSourceProvider {

    private final DynamicDataSourceQueryProperties queryProperties;

    private final StringEncryptor stringEncryptor;

    public JdbcDynamicDataSourceProvider(DefaultDataSourceCreator defaultDataSourceCreator,
            StringEncryptor stringEncryptor, DataSourceProperties properties,
            DynamicDataSourceQueryProperties queryProperties) {
        super(defaultDataSourceCreator, properties.getDriverClassName(), properties.getUrl(), properties.getUsername(),
                properties.getPassword());
        this.stringEncryptor = stringEncryptor;
        this.queryProperties = queryProperties;
    }

    /**
     * 加载所有数据源
     * @return 所有数据源
     */
    @Override
    public Map<String, DataSource> loadDataSources() {
        if (!isQueryDsEnabled()) {
            log.debug("spring.datasource.dynamic.query-ds-enabled=false，已关闭数据库配置表加载");
            return Collections.emptyMap();
        }
        return super.loadDataSources();
    }

    /**
     * 执行语句获得数据源参数
     * @param statement 语句
     * @return 数据源参数
     * @throws SQLException sql异常
     */
    @Override
    protected Map<String, DataSourceProperty> executeStmt(Statement statement) throws SQLException {

        Map<String, DataSourceProperty> map = new HashMap<>(8);

        try {
            // 使用 PreparedStatement 防止 SQL 注入。
            PreparedStatement pstmt = statement.getConnection().prepareStatement(queryProperties.getQueryDsSql());
            pstmt.setString(1, YesNoEnum.NO.getCode()); // del_flag参数

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String name = rs.getString(DataSourceConstants.NAME);
                String username = rs.getString(DataSourceConstants.DS_USER_NAME);
                String password = rs.getString(DataSourceConstants.DS_USER_PWD);
                Integer confType = rs.getInt(DataSourceConstants.DS_CONFIG_TYPE);
                String dsType = rs.getString(DataSourceConstants.DS_TYPE);
                if (!DsTypeEnum.MYSQL.getDbName().equals(dsType)) {
                    log.warn("跳过非 MySQL 扩展数据源：{}", name);
                    continue;
                }

                String url;
                // JDBC 配置形式
                DsTypeEnum urlEnum = DsTypeEnum.MYSQL;
                if (DsConfTypeEnum.JDBC.getType().equals(confType)) {
                    url = rs.getString(DataSourceConstants.DS_JDBC_URL);
                }
                else {
                    String host = rs.getString(DataSourceConstants.DS_HOST);
                    String port = rs.getString(DataSourceConstants.DS_PORT);
                    String dsName = rs.getString(DataSourceConstants.DS_NAME);
                    url = String.format(urlEnum.getUrl(), host, port, dsName);
                }
                if (!DsTypeEnum.isMysqlUrl(url)) {
                    log.warn("扩展数据源 {} 的 JDBC URL 需要使用 MySQL 格式", name);
                    continue;
                }

                DataSourceProperty property = new DataSourceProperty();
                property.setUsername(username);
                property.setPassword(stringEncryptor.decrypt(password));
                property.setType(HikariDataSource.class);
                property.getHikari().setConnectionTestQuery(urlEnum.getValidationQuery());
                property.setUrl(url);

                map.put(name, property);
            }

            // 关闭PreparedStatement和ResultSet
            rs.close();
            pstmt.close();

        }
        catch (Exception e) {
            log.warn("动态数据源配置表异常:{}", e.getMessage());
        }

        return map;
    }

    /**
     * 是否开启从数据库配置表加载扩展数据源
     * @return true 开启（默认）；仅显式配置为 false 时关闭
     */
    boolean isQueryDsEnabled() {
        return queryProperties.isQueryDsEnabled();
    }

}
