/*
 * Copyright (c) 2020 pig4cloud Authors. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.pig4cloud.pig.auth.service;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.TemporalAccessorUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pig4cloud.pig.admin.api.service.TokenService;
import com.pig4cloud.pig.admin.api.vo.TokenVO;
import com.pig4cloud.pig.common.core.constant.CacheConstants;
import com.pig4cloud.pig.common.core.constant.CommonConstants;
import com.pig4cloud.pig.common.core.constant.SecurityConstants;
import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.data.cache.RedisUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PigTokenService implements TokenService {

    private final OAuth2AuthorizationService authorizationService;

    private final CacheManager cacheManager;

    private final ApplicationEventPublisher eventPublisher;

    /**
     * 移除指定令牌
     * @param token 需要移除的令牌
     * @return 操作结果，成功返回true
     */
    @Override
    public R<Boolean> removeToken(String token) {
        OAuth2Authorization authorization = authorizationService.findByToken(token, OAuth2TokenType.ACCESS_TOKEN);
        if (authorization == null) {
            return R.ok();
        }

        OAuth2Authorization.Token<OAuth2AccessToken> accessToken = authorization.getAccessToken();
        if (accessToken == null || StrUtil.isBlank(accessToken.getToken().getTokenValue())) {
            return R.ok();
        }
        // 清空用户信息
        cacheManager.getCache(CacheConstants.USER_DETAILS).evict(authorization.getPrincipalName());
        // 清空access token
        authorizationService.remove(authorization);
        // 处理自定义退出事件，保存相关日志
        eventPublisher.publishEvent(new LogoutSuccessEvent(new PreAuthenticatedAuthenticationToken(
                authorization.getPrincipalName(), authorization.getRegisteredClientId())));
        return R.ok();
    }

    /**
     * 分页查询token列表
     * @param params 查询参数，包含分页参数(current,size)和可选用户名过滤条件(username)
     * @return 分页结果，包含token列表和总数
     */
    @Override
    public R<Page<TokenVO>> getTokenPage(Map<String, Object> params) {
        // 根据username参数获取对应数据
        String username = MapUtil.getStr(params, SecurityConstants.DETAILS_USERNAME);
        String usernameKey = String.format("token::username::%s::*::*", username);
        String key = "token::username::*::*";
        int current = MapUtil.getInt(params, CommonConstants.CURRENT);
        int size = MapUtil.getInt(params, CommonConstants.SIZE);

        // 根据是否有username参数选择不同的查询key
        String searchKey = StrUtil.isNotBlank(username) ? usernameKey : key;
        Set<String> keys = RedisUtils.keys(searchKey);

        // 分页处理
        List<String> pages = keys.stream().skip((current - 1) * size).limit(size).toList();
        Page<TokenVO> result = new Page<>(current, size);

        List<TokenVO> tokenVoList = pages.stream().map(keyName -> {
            // 从key名称解析信息: token::username::{username}::{clientId}::{tokenId}
            String[] keyParts = keyName.split("::");
            if (keyParts.length < 5) {
                return null;
            }

            TokenVO tokenVo = new TokenVO();
            // 从key解析username
            String keyUsername = keyParts[2];
            tokenVo.setUsername(keyUsername);
            tokenVo.setClientId(keyParts[3]);
            tokenVo.setId(keyParts[4]);
            tokenVo.setAccessToken(keyParts[4]);
            // 获取TTL作为过期时间
            Long ttl = RedisUtils.getExpire(keyName);
            // TTL是秒数，转换为过期时间
            long expiresAtMillis = System.currentTimeMillis() + (ttl * 1000);
            String expiresAt = TemporalAccessorUtil.format(java.time.Instant.ofEpochMilli(expiresAtMillis),
                    DatePattern.NORM_DATETIME_PATTERN);
            tokenVo.setExpiresAt(expiresAt);
            return tokenVo;
        }).filter(Objects::nonNull).toList();

        result.setRecords(tokenVoList);
        result.setTotal(keys.size());
        return R.ok(result);
    }

}
