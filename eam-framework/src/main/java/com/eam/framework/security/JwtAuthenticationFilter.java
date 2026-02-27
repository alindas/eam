package com.eam.framework.security;

import com.eam.common.constant.Constants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT认证过滤器
 *
 * 【过滤器（Filter）是什么？】
 * 过滤器是Servlet规范中的概念，它会在请求到达Controller之前执行。
 * 可以用来做：身份认证、日志记录、跨域处理等。
 *
 * 请求的执行顺序：
 * 浏览器 → 过滤器1 → 过滤器2 → ... → Controller → 返回响应
 *
 * 【OncePerRequestFilter】
 * Spring提供的过滤器基类，保证每次请求只执行一次过滤逻辑。
 * （有些情况下Filter可能会被调用多次，继承这个类可以避免）
 *
 * 【本过滤器的作用】
 * 1. 从请求头中提取JWT Token
 * 2. 验证Token是否有效
 * 3. 从Redis中获取用户信息
 * 4. 将用户信息设置到Spring Security的上下文中
 * 这样后续的Controller就可以知道"当前请求是谁发的"
 *
 * 【@RequiredArgsConstructor】
 * Lombok注解：为所有final字段生成构造方法
 * 配合Spring的构造方法注入，自动注入依赖
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** JWT工具类（final字段 + @RequiredArgsConstructor = 自动注入） */
    private final JwtUtils jwtUtils;

    /** Redis操作模板（用于获取缓存的用户信息） */
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 过滤器核心方法 - 每个请求都会经过这里
     *
     * @param request     HTTP请求对象（包含请求头、参数等信息）
     * @param response    HTTP响应对象
     * @param filterChain 过滤器链（调用chain.doFilter()让请求继续往下走）
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 1. 从请求头中提取Token
        String token = extractToken(request);

        // 2. 如果Token不为空，进行验证
        if (StringUtils.hasText(token) && jwtUtils.validateToken(token)) {
            // 3. 从Token中解析出用户ID
            Long userId = jwtUtils.getUserIdFromToken(token);

            if (userId != null) {
                // 4. 从Redis中获取完整的用户信息
                // Key格式：login_token:1（login_token: + 用户ID）
                String redisKey = Constants.REDIS_TOKEN_PREFIX + userId;
                LoginUser loginUser = (LoginUser) redisTemplate.opsForValue().get(redisKey);

                if (loginUser != null) {
                    // 5. 创建Spring Security的认证Token
                    // 三个参数：用户信息、凭证（null因为已经验证过了）、权限列表
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    loginUser,
                                    null,
                                    loginUser.getAuthorities()
                            );

                    // 设置请求详情（IP地址、Session ID等）
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // 6. 将认证信息存入Spring Security的上下文
                    // 这样在Controller中就可以获取当前登录用户的信息
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        }

        // 7. 放行请求，继续执行后续的过滤器和Controller
        // 如果没有设置认证信息，Spring Security会认为用户未登录
        filterChain.doFilter(request, response);
    }

    /**
     * 从HTTP请求头中提取JWT Token
     *
     * 请求头格式：Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.xxxxx.xxxxx
     * 需要去掉"Bearer "前缀，只保留Token部分
     *
     * @param request HTTP请求
     * @return Token字符串，如果不存在返回null
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        // StringUtils.hasText() 判断字符串不为null且不为空且不全是空格
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7); // "Bearer ".length() = 7
        }
        return null;
    }
}
