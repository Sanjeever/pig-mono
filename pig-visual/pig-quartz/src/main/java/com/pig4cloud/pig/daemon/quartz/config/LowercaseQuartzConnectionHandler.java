package com.pig4cloud.pig.daemon.quartz.config;

import org.quartz.impl.jdbcjobstore.AttributeRestoringConnectionInvocationHandler;

import java.lang.reflect.Method;
import java.sql.Connection;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class LowercaseQuartzConnectionHandler extends AttributeRestoringConnectionInvocationHandler {

    private static final Pattern SQL_PART = Pattern.compile("('(?:''|[^'])*')|[^']+");

    LowercaseQuartzConnectionHandler(Connection connection) {
        super(connection);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if ("prepareStatement".equals(method.getName())) {
            args[0] = SQL_PART.matcher((String) args[0])
                .replaceAll(part -> Matcher
                    .quoteReplacement(part.group(1) != null ? part.group(1) : part.group().toLowerCase(Locale.ROOT)));
        }
        return super.invoke(proxy, method, args);
    }

}
