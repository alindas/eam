package com.eam.framework.config;

import com.eam.framework.security.JwtAuthenticationEntryPoint;
import com.eam.framework.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 安全配置类
 *
 * 【Spring Security是什么？】
 * Spring Security是Spring生态中的安全框架，提供：
 * 1. 身份认证（Authentication）：验证"你是谁"
 * 2. 授权（Authorization）：验证"你能做什么"
 *
 * 【Spring Boot 3 / Security 6 的变化】
 * 旧版本使用 WebSecurityConfigurerAdapter（继承方式），
 * 新版本改为使用 @Bean 注册 SecurityFilterChain（组合方式）。
 *
 * 【注解说明】
 * @Configuration - 标识这是一个配置类（相当于XML配置文件的Java替代品）
 * @EnableWebSecurity - 启用Spring Security的Web安全功能
 * @EnableMethodSecurity - 启用方法级别的权限控制
 *   开启后可以在Controller方法上使用 @PreAuthorize("hasAuthority('system:user:list')")
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    /** JWT认证过滤器 */
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /** JWT认证失败处理器 */
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    /**
     * 安全过滤器链配置
     *
     * 这个方法定义了哪些URL需要认证、哪些不需要，以及如何处理认证失败等。
     *
     * 【@Bean注解】
     * @Bean标注的方法，其返回值会被注册为Spring容器中的Bean。
     * 其他组件可以通过@Autowired注入使用。
     *
     * 【Lambda表达式】
     * Java 8引入的简洁写法。
     * csrf -> csrf.disable() 等价于：
     * new Customizer<CsrfConfigurer>() {
     *     public void customize(CsrfConfigurer csrf) { csrf.disable(); }
     * }
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 1. 关闭CSRF防护
            // CSRF（跨站请求伪造）防护主要用于表单提交的场景
            // 前后端分离项目使用JWT Token认证，不需要CSRF防护
            .csrf(AbstractHttpConfigurer::disable)

            // 2. 设置Session策略为STATELESS（无状态）
            // 因为我们使用JWT，不需要Session来保存登录状态
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // 3. 配置请求授权规则
            .authorizeHttpRequests(auth -> auth
                // 允许登录和注册接口匿名访问（不需要Token）
                .requestMatchers("/auth/login", "/auth/register").permitAll()
                // 允许静态资源访问
                .requestMatchers("/favicon.ico", "/error").permitAll()
                // 允许OPTIONS预检请求（CORS跨域需要）
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // 其他所有请求都需要认证（必须携带有效Token）
                .anyRequest().authenticated()
            )

            // 4. 设置认证失败处理器
            .exceptionHandling(exception ->
                exception.authenticationEntryPoint(jwtAuthenticationEntryPoint)
            )

            // 5. 添加JWT过滤器
            // 将我们的JWT过滤器添加到Spring Security的UsernamePasswordAuthenticationFilter之前
            // 这样每个请求会先经过JWT过滤器进行Token验证
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 密码加密器
     *
     * 【BCrypt加密】
     * BCrypt是一种单向哈希算法，专门为密码加密设计：
     * 1. 不可逆：无法从密文还原出原文
     * 2. 自带盐值：相同密码每次加密结果不同
     * 3. 可配置强度：通过增加计算轮次来提高安全性
     *
     * 示例：
     * 原始密码：admin123
     * BCrypt加密后：$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 认证管理器
     *
     * AuthenticationManager是Spring Security的核心接口，
     * 负责协调认证流程。在登录时需要使用它来验证用户名和密码。
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
