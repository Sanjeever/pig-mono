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

package com.pig4cloud.pig.auth.endpoint;

import cn.hutool.core.util.StrUtil;
import com.pig4cloud.pig.admin.api.entity.SysOauthClientDetails;
import com.pig4cloud.pig.admin.api.service.TokenService;
import com.pig4cloud.pig.auth.support.core.AuthCaptchaSupport;
import com.pig4cloud.pig.auth.support.core.OauthClientDetailsLoader;
import com.pig4cloud.pig.auth.support.core.AuthErrorCodes;
import com.pig4cloud.pig.common.core.util.MsgUtils;
import com.pig4cloud.pig.common.core.util.R;
import com.pig4cloud.pig.common.security.util.OAuth2ErrorCodesExpand;
import com.pig4cloud.pig.common.security.util.OAuthClientException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.security.Principal;
import java.util.Objects;
import java.util.Set;

/**
 * @author lengleng
 * @date 2019/2/1 删除token端点
 */
@Slf4j
@RestController
@RequestMapping
@RequiredArgsConstructor
public class PigTokenEndpoint {

    private static final String DEFAULT_FORM_CLIENT_ID = "pig";

    private final OAuth2AuthorizationService authorizationService;

    private final OauthClientDetailsLoader clientDetailsLoader;

    private final TokenService tokenService;

    private final AuthCaptchaSupport authCaptchaSupport;

    /**
     * 认证页面
     * @param modelAndView
     * @param error 表单登录失败处理回调的错误信息
     * @return ModelAndView
     */
    @GetMapping("/token/login")
    public ModelAndView require(ModelAndView modelAndView, @RequestParam(required = false) String error,
            HttpServletRequest request, HttpServletResponse response) {
        modelAndView.setViewName("ftl/login");
        // Note: XSS prevention is handled by FreeMarker template using ?html directive
        modelAndView.addObject("error", error);

        String authClientId = StrUtil.blankToDefault(
                authCaptchaSupport.resolveAuthorizationClientId(request, response, true), DEFAULT_FORM_CLIENT_ID);

        modelAndView.addObject("authClientId", authClientId);
        modelAndView.addObject("showCaptcha", authCaptchaSupport.isCaptchaEnabled(authClientId));
        return modelAndView;
    }

    /**
     * 授权码模式：确认页面
     * @return {@link ModelAndView }
     */
    @GetMapping("/oauth2/confirm_access")
    public ModelAndView confirm(Principal principal, ModelAndView modelAndView,
            @RequestParam(OAuth2ParameterNames.CLIENT_ID) String clientId,
            @RequestParam(OAuth2ParameterNames.SCOPE) String scope,
            @RequestParam(OAuth2ParameterNames.STATE) String state) {
        SysOauthClientDetails clientDetails = clientDetailsLoader.getByClientId(clientId);
        if (Objects.isNull(clientDetails)) {
            throw new OAuthClientException(OAuth2ErrorCodes.INVALID_CLIENT,
                    MsgUtils.getMessage(AuthErrorCodes.AUTH_CLIENT_INVALID));
        }

        Set<String> authorizedScopes = StringUtils.commaDelimitedListToSet(clientDetails.getScope());
        // Note: XSS prevention is handled by FreeMarker template using ?html directive
        modelAndView.addObject("clientId", clientId);
        modelAndView.addObject("state", state);
        modelAndView.addObject("scopeList", authorizedScopes);
        modelAndView.addObject("principalName", principal.getName());
        modelAndView.setViewName("ftl/confirm");
        return modelAndView;
    }

    /**
     * 注销并删除令牌
     * @param authHeader auth 标头
     * @return {@link R }<{@link Boolean }>
     */
    @DeleteMapping("/token/logout")
    public R<Boolean> logout(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
        if (StrUtil.isBlank(authHeader)) {
            return R.ok();
        }

        String tokenValue = authHeader.replace(OAuth2AccessToken.TokenType.BEARER.getValue(), StrUtil.EMPTY).trim();
        return tokenService.removeToken(tokenValue);
    }

    /**
     * 校验token
     * @param token 令牌
     * @return
     */
    @SneakyThrows
    @GetMapping("/token/check_token")
    public R<OAuth2AccessToken> checkToken(String token, HttpServletResponse response, HttpServletRequest request) {
        ServletServerHttpResponse httpResponse = new ServletServerHttpResponse(response);

        if (StrUtil.isBlank(token)) {
            httpResponse.setStatusCode(HttpStatus.UNAUTHORIZED);
            return R.failed(OAuth2ErrorCodesExpand.TOKEN_MISSING);
        }
        OAuth2Authorization authorization = authorizationService.findByToken(token, OAuth2TokenType.ACCESS_TOKEN);

        // 如果令牌不存在 返回401
        if (authorization == null || authorization.getAccessToken() == null) {
            httpResponse.setStatusCode(HttpStatus.UNAUTHORIZED);
            return R.failed(OAuth2ErrorCodesExpand.INVALID_BEARER_TOKEN);
        }

        // 获取令牌
        return R.ok(Objects.requireNonNull(authorization).getAccessToken().getToken());
    }

}
