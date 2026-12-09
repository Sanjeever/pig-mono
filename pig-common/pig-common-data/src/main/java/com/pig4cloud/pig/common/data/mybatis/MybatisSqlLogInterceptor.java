package com.pig4cloud.pig.common.data.mybatis;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.util.TablesNamesFinder;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;

import java.sql.Statement;
import java.util.List;

/**
 * 记录 MyBatis 执行的 SQL 和耗时。
 */
@Slf4j
@RequiredArgsConstructor
@Intercepts({
        @Signature(type = StatementHandler.class, method = "query", args = { Statement.class, ResultHandler.class }),
        @Signature(type = StatementHandler.class, method = "queryCursor", args = Statement.class),
        @Signature(type = StatementHandler.class, method = "update", args = Statement.class) })
public class MybatisSqlLogInterceptor implements Interceptor {

    private final PigMybatisProperties properties;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        if (!properties.isShowSql() || !log.isInfoEnabled()) {
            return invocation.proceed();
        }

        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
        String sql = statementHandler.getBoundSql().getSql();
        long start = System.nanoTime();
        Object result = invocation.proceed();
        double millis = (System.nanoTime() - start) / 1_000_000.0;
        if (!matchesSkippedTable(sql, properties.getSkipTable())) {
            log.info("SQL ({} ms): {}", String.format("%.3f", millis), sql.trim());
        }
        return result;
    }

    private boolean matchesSkippedTable(String sql, List<String> skippedTables) {
        if (skippedTables.isEmpty()) {
            return false;
        }
        try {
            String[] patterns = skippedTables.toArray(String[]::new);
            return TablesNamesFinder.findTables(sql)
                .stream()
                .anyMatch(table -> StrUtil.containsAnyIgnoreCase(table, patterns));
        }
        catch (JSQLParserException ex) {
            log.debug("无法从 SQL 日志提取表名", ex);
            return false;
        }
    }

}
