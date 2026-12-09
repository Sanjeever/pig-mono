package com.pig4cloud.pig.common.datasource.util;

import cn.hutool.core.util.StrUtil;
import com.pig4cloud.pig.common.core.exception.CheckedException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author lengleng
 * @date 2020/12/11
 * <p>
 * 数据源类型枚举，包含 JDBC URL 模板、连接验证语句、描述及 AnyLine 解析适配器等元数据。
 */
@Getter
@AllArgsConstructor
public enum DsTypeEnum {

    /**
     * mysql 数据库
     */
    MYSQL("mysql",
            "jdbc:mysql://%s:%s/%s?characterEncoding=utf8"
                    + "&zeroDateTimeBehavior=convertToNull&useSSL=false&useJDBCCompliantTimezoneShift=true"
                    + "&useLegacyDatetimeCode=false&allowMultiQueries=true&allowPublicKeyRetrieval=true",
            "select 1", "mysql8 链接", "org.anyline.data.jdbc.mysql.MySQLAdapter");

    private final String dbName;

    private final String url;

    private final String validationQuery;

    private final String description;

    /**
     * AnyLine JDBC 解析适配器的全类名，用于运行时检测对应数据库方言插件是否已加载。
     */
    private final String anylineAdapter;

    public static DsTypeEnum get(String dsType) {
        if (!MYSQL.dbName.equals(dsType)) {
            throw new CheckedException("仅支持 MySQL 数据源");
        }
        return MYSQL;
    }

    public static boolean isMysqlUrl(String url) {
        return StrUtil.startWithIgnoreCase(url, "jdbc:mysql:") || StrUtil.startWithIgnoreCase(url, "jdbc:mysql+srv:");
    }

}
