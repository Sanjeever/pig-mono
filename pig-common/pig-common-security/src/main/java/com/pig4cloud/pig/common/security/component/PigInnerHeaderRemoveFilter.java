package com.pig4cloud.pig.common.security.component;

import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.util.StrUtil;
import com.pig4cloud.pig.common.core.constant.SecurityConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 拒绝来自外部连接的内部调用标头
 * <p>
 * 反向代理应清除外部请求携带的内部调用标头
 *
 * @author lengleng
 * @date 2025/09/26
 */
@Slf4j
public class PigInnerHeaderRemoveFilter extends OncePerRequestFilter {

    /**
     * 执行过滤器内部处理逻辑
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param filterChain 过滤器链
     * @throws ServletException 如果发生servlet相关异常
     * @throws IOException 如果发生I/O异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        // 使用连接地址，避免信任调用者可伪造的转发头。
        String clientIP = request.getRemoteAddr();

        // 允许 127.0.0.1 请求直接通过
        if (Ipv4Util.LOCAL_IP.equals(clientIP)) {
            filterChain.doFilter(request, response);
            return;
        }

        String fromHeader = request.getHeader(SecurityConstants.FROM);
        // 非 127.0.0.1 请求，没有配置 from header ，直接跳过
        if (StrUtil.isBlank(fromHeader)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 非 127.0.0.1，配置了 from header ，直接拒绝访问
        log.warn("请求 IP {}，疑似进行系统注入操作，请注意", clientIP);
        response.setStatus(HttpStatus.FORBIDDEN.value());
    }

}
