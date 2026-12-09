package com.pig4cloud.pig.common.datasource.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author lengleng
 * @date 2019-05-14
 * <p>
 * 从数据库加载扩展数据源的配置。
 */
@Data
@ConfigurationProperties("spring.datasource.dynamic")
public class DynamicDataSourceQueryProperties {

    /**
     * 查询数据源的 SQL（使用参数化查询防止 SQL 注入）
     */
    private String queryDsSql = "select * from gen_datasource_conf where del_flag = ?";

    /**
     * 是否从数据库配置表加载扩展数据源，默认开启
     */
    private boolean queryDsEnabled = true;

}
