package com.pig4cloud.pig.daemon.quartz.config;

import org.springframework.scheduling.quartz.LocalDataSourceJobStore;

import java.lang.reflect.Proxy;
import java.sql.Connection;

public class LowercaseQuartzJobStore extends LocalDataSourceJobStore {

    @Override
    protected Connection getAttributeRestoringConnection(Connection connection) {
        // Quartz 在 JDBC 代理、触发器代理和数据库锁中分别生成 SQL。
        LowercaseQuartzConnectionHandler handler = new LowercaseQuartzConnectionHandler(connection);
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[] { Connection.class }, handler);
    }

}
