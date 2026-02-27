package com.eam.framework.security;

import com.eam.common.core.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * JWT认证失败处理器
 *
 * 【AuthenticationEntryPoint接口】
 * 当用户未登录（没有提供Token）或Token无效时，
 * Spring Security会调用这个处理器。
 *
 * 默认情况下，Spring Security会返回一个HTML登录页面（302重定向），
 * 但在前后端分离项目中，我们需要返回JSON格式的错误信息。
 *
 * 所以我们自定义这个处理器，返回统一的JSON响应。
 */
@Slf4j
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    /**
     * 认证失败时执行的方法
     *
     * @param request       HTTP请求
     * @param response      HTTP响应
     * @param authException 认证异常信息
     */
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        log.warn("认证失败 - 请求地址: {}, 错误信息: {}", request.getRequestURI(), authException.getMessage());

        // 设置响应状态码为401（未授权）
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        // 设置响应类型为JSON
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        // 设置字符编码为UTF-8（避免中文乱码）
        response.setCharacterEncoding("UTF-8");

        // 构造统一的错误响应
        Result<Void> result = Result.error(401, "未登录或Token已过期，请重新登录");

        // 使用Jackson将Result对象转为JSON字符串并写入响应
        ObjectMapper objectMapper = new ObjectMapper();
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
