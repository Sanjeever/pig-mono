package com.pig4cloud.pig.common.datasource.config;

import com.baomidou.dynamic.datasource.creator.DefaultDataSourceCreator;
import com.baomidou.dynamic.datasource.creator.DataSourceProperty;
import com.pig4cloud.pig.common.datasource.support.DataSourceConstants;
import org.jasypt.encryption.StringEncryptor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link JdbcDynamicDataSourceProvider} 单元测试：验证 query-ds-enabled 开关的默认开启与显式关闭行为
 *
 * @author lengleng
 * @date 2026/7/6
 */
class JdbcDynamicDataSourceProviderTests {

    @Test
    void enablesJdbcTableLoadingByDefault() {
        DynamicDataSourceQueryProperties properties = new DynamicDataSourceQueryProperties();
        JdbcDynamicDataSourceProvider provider = newProvider(properties);

        assertThat(provider.isQueryDsEnabled()).isTrue();
    }

    @Test
    void skipsJdbcTableLoadingWhenDisabledExplicitly() {
        DynamicDataSourceQueryProperties properties = new DynamicDataSourceQueryProperties();
        properties.setQueryDsEnabled(false);

        JdbcDynamicDataSourceProvider provider = newProvider(properties);

        assertThat(provider.loadDataSources()).isEmpty();
        assertThat(provider.isQueryDsEnabled()).isFalse();
    }

    @Test
    void skipsLegacyDatasourceAndLoadsFollowingMysqlDatasource() throws Exception {
        DynamicDataSourceQueryProperties properties = new DynamicDataSourceQueryProperties();
        Statement statement = mock(Statement.class);
        Connection connection = mock(Connection.class);
        PreparedStatement query = mock(PreparedStatement.class);
        ResultSet rows = mock(ResultSet.class);
        when(statement.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(properties.getQueryDsSql())).thenReturn(query);
        when(query.executeQuery()).thenReturn(rows);
        when(rows.next()).thenReturn(true, true, false);
        when(rows.getString(DataSourceConstants.NAME)).thenReturn("legacy_pg", "codegen_mysql");
        when(rows.getString(DataSourceConstants.DS_TYPE)).thenReturn("pg", "mysql");
        when(rows.getInt(DataSourceConstants.DS_CONFIG_TYPE)).thenReturn(1);
        when(rows.getString(DataSourceConstants.DS_JDBC_URL)).thenReturn("jdbc:mysql://localhost:3306/codegen");

        Map<String, DataSourceProperty> sources = newProvider(properties).executeStmt(statement);

        assertThat(sources).containsOnlyKeys("codegen_mysql");
        assertThat(sources.get("codegen_mysql").getUrl()).isEqualTo("jdbc:mysql://localhost:3306/codegen");
    }

    private static JdbcDynamicDataSourceProvider newProvider(DynamicDataSourceQueryProperties queryProperties) {
        StringEncryptor stringEncryptor = mock(StringEncryptor.class);
        when(stringEncryptor.decrypt(nullable(String.class))).thenAnswer(invocation -> invocation.getArgument(0));
        return new JdbcDynamicDataSourceProvider(new DefaultDataSourceCreator(), stringEncryptor,
                new DataSourceProperties(), queryProperties);
    }

}
