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
package com.pig4cloud.pig.codegen.util;

import com.mysql.cj.conf.ConnectionUrlParser;
import com.mysql.cj.conf.PropertyKey;
import com.pig4cloud.pig.common.core.exception.CheckedException;
import com.pig4cloud.pig.common.datasource.util.DsTypeEnum;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * JDBC URL 危险参数校验器。
 *
 * @author lengleng
 */
public final class JdbcUrlSecurityValidator {

    private static final Set<String> MYSQL_UNSAFE_PARAMETERS = normalizedSet(
            PropertyKey.allowLoadLocalInfile.getKeyName(), PropertyKey.allowLoadLocalInfileInPath.getKeyName(),
            PropertyKey.allowUrlInLocalInfile.getKeyName(), PropertyKey.authenticationPlugins.getKeyName(),
            PropertyKey.authenticationOpenidConnectCallbackHandler.getKeyName(),
            PropertyKey.authenticationWebAuthnCallbackHandler.getKeyName(),
            PropertyKey.clientCertificateKeyStoreUrl.getKeyName(), PropertyKey.defaultAuthenticationPlugin.getKeyName(),
            PropertyKey.connectionLifecycleInterceptors.getKeyName(), PropertyKey.exceptionInterceptors.getKeyName(),
            PropertyKey.queryInterceptors.getKeyName(), PropertyKey.idTokenFile.getKeyName(),
            PropertyKey.ociConfigFile.getKeyName(), PropertyKey.propertiesTransform.getKeyName(),
            PropertyKey.socketFactory.getKeyName(), PropertyKey.logger.getKeyName(),
            PropertyKey.profilerEventHandler.getKeyName(), PropertyKey.queryInfoCacheFactory.getKeyName(),
            PropertyKey.serverConfigCacheFactory.getKeyName(), PropertyKey.serverRSAPublicKeyFile.getKeyName(),
            PropertyKey.trustCertificateKeyStoreUrl.getKeyName(), "autoDeserialize", "statementInterceptors");

    private JdbcUrlSecurityValidator() {
    }

    /**
     * 校验 JDBC URL 中是否包含危险参数。
     * @param url JDBC URL
     */
    public static void validate(String url) {
        if (!DsTypeEnum.isMysqlUrl(url)) {
            throw new CheckedException("仅支持 MySQL JDBC URL");
        }

        boolean containsUnsafeParameter;
        try {
            ConnectionUrlParser parser = ConnectionUrlParser.parseConnectionString(url);
            containsUnsafeParameter = Stream
                .concat(parser.getProperties().keySet().stream(),
                        parser.getHosts().stream().flatMap(host -> host.getHostProperties().keySet().stream()))
                .map(JdbcUrlSecurityValidator::normalize)
                .anyMatch(MYSQL_UNSAFE_PARAMETERS::contains);
        }
        catch (RuntimeException e) {
            throw new CheckedException("JDBC URL 参数格式不合法");
        }
        if (containsUnsafeParameter) {
            throw new CheckedException("JDBC URL 包含不安全参数");
        }
    }

    private static Set<String> normalizedSet(String... parameters) {
        return Arrays.stream(parameters)
            .map(JdbcUrlSecurityValidator::normalize)
            .collect(Collectors.toUnmodifiableSet());
    }

    private static String normalize(String parameter) {
        return parameter.trim().toLowerCase(Locale.ROOT);
    }

}
