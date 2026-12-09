package com.pig4cloud.pig.daemon.quartz.config;

import org.quartz.impl.jdbcjobstore.AttributeRestoringConnectionInvocationHandler;
import org.springframework.scheduling.quartz.LocalDataSourceJobStore;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LowercaseQuartzJobStore extends LocalDataSourceJobStore {

    private static final Pattern SQL_PART = Pattern.compile("('(?:''|[^'])*')|[^']+");

    @Override
    protected Connection getAttributeRestoringConnection(Connection connection) {
        // Quartz 在 JDBC 代理、触发器代理和数据库锁中分别生成 SQL。
        var handler = new AttributeRestoringConnectionInvocationHandler(connection) {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                if ("prepareStatement".equals(method.getName())) {
                    args[0] = SQL_PART.matcher((String) args[0])
                        .replaceAll(part -> Matcher.quoteReplacement(
                                part.group(1) != null ? part.group(1) : part.group().toLowerCase(Locale.ROOT)));
                }
                return super.invoke(proxy, method, args);
            }
        };
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[] { Connection.class }, handler);
    }

}
