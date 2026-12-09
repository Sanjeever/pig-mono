package com.pig4cloud.pig.common.data.mybatis;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Mybatis 配置
 *
 * @author lengleng
 * @date 2021/6/3
 */
@Data
@ConfigurationProperties("pig.mybatis")
public class PigMybatisProperties {

    /**
     * 是否记录 MyBatis SQL 语句
     */
    private boolean showSql = true;

    /**
     * 跳过表
     */
    private List<String> skipTable = new ArrayList<>();

}
