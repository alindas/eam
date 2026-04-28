package com.eam.framework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * 跨域配置类
 *
 * 【什么是跨域（CORS）？】
 * 浏览器有"同源策略"的安全限制：
 * 只有协议（http/https）、域名、端口号都相同的请求才是"同源"的。
 *
 * 例如：
 * 前端：http://localhost:5173（Vue开发服务器）
 * 后端：http://localhost:8080（Spring Boot服务器）
 * 端口不同，属于"跨域"，浏览器默认会阻止这种请求。
 *
 * 解决方案：后端配置CORS，告诉浏览器"允许前端跨域访问"。
 *
 * 【CORS请求流程】
 * 1. 浏览器先发送一个OPTIONS预检请求（Preflight）
 * 2. 服务器返回允许的来源、方法、头部等信息
 * 3. 浏览器检查通过后，才发送真正的请求
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // 允许所有来源访问（开发环境）
        // 生产环境建议改为具体的前端地址，如：config.addAllowedOrigin("https://www.example.com")
        config.addAllowedOriginPattern("*");

        // 允许携带Cookie和认证信息
        config.setAllowCredentials(true);

        // 允许所有HTTP方法（GET、POST、PUT、DELETE等）
        config.addAllowedMethod("*");

        // 允许所有请求头
        config.addAllowedHeader("*");

        // 预检请求的有效期（秒），在此期间浏览器不会重复发送预检请求
        config.setMaxAge(3600L);

        // 设置哪些URL路径需要应用CORS配置
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config); // /** 表示所有路径

        return new CorsFilter(source);
    }
}
