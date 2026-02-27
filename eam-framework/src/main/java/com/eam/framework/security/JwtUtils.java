package com.eam.framework.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类 - 负责Token的生成、解析和验证
 *
 * 【什么是JWT？】
 * JWT（JSON Web Token）是一种无状态的身份认证方案。
 * 传统的Session方案需要在服务器存储登录状态，而JWT将用户信息编码在Token中，
 * 服务器不需要存储任何状态，只需验证Token是否合法。
 *
 * 【JWT的结构】
 * JWT由三部分组成，用"."分隔：
 * Header.Payload.Signature
 *
 * 1. Header（头部）：声明类型和签名算法
 * 2. Payload（载荷）：存储用户信息（如userId、username）
 * 3. Signature（签名）：使用密钥对前两部分进行签名，防止篡改
 *
 * 【JWT认证流程】
 * 1. 用户登录成功 → 服务器生成JWT Token → 返回给前端
 * 2. 前端将Token保存（localStorage或Cookie）
 * 3. 后续每次请求，前端在Header中携带Token：Authorization: Bearer xxxxx
 * 4. 服务器解析Token → 获取用户信息 → 判断是否有权访问
 *
 * 【@Component注解】
 * 将这个类注册为Spring Bean，由Spring容器管理
 * 其他类可以通过@Autowired注入使用
 *
 * 【@Value注解】
 * 从application.yml配置文件中读取值
 * 例如：@Value("${jwt.secret}") 会读取配置文件中jwt.secret的值
 */
@Slf4j
@Component
public class JwtUtils {

    /** JWT签名密钥（从配置文件读取） */
    @Value("${jwt.secret}")
    private String secret;

    /** Token过期时间（毫秒） */
    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * 生成JWT Token
     *
     * @param userId   用户ID
     * @param username 用户名
     * @return JWT Token字符串
     */
    public String generateToken(Long userId, String username) {
        // 创建Token的载荷（Payload），存储自定义信息
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);

        // 获取当前时间和过期时间
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        // 使用JJWT库构建Token
        return Jwts.builder()
                .claims(claims)                                    // 设置载荷
                .subject(username)                                 // 设置主题（通常是用户名）
                .issuedAt(now)                                     // 设置签发时间
                .expiration(expiryDate)                            // 设置过期时间
                .signWith(getSigningKey(), Jwts.SIG.HS256)        // 使用HS256算法和密钥进行签名
                .compact();                                        // 生成最终的Token字符串
    }

    /**
     * 从Token中解析出用户ID
     *
     * @param token JWT Token
     * @return 用户ID，解析失败返回null
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims == null) {
            return null;
        }
        // claims.get("userId") 返回的是Object类型，需要转换
        Object userId = claims.get("userId");
        if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        }
        return (Long) userId;
    }

    /**
     * 从Token中解析出用户名
     *
     * @param token JWT Token
     * @return 用户名，解析失败返回null
     */
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims != null ? claims.getSubject() : null;
    }

    /**
     * 验证Token是否有效（未过期且签名正确）
     *
     * @param token JWT Token
     * @return true=有效，false=无效
     */
    public boolean validateToken(String token) {
        return parseToken(token) != null;
    }

    /**
     * 解析Token，获取载荷中的信息
     *
     * 【异常处理】
     * Token可能因为以下原因解析失败：
     * - ExpiredJwtException：Token已过期
     * - MalformedJwtException：Token格式错误
     * - SignatureException：签名验证失败（Token被篡改）
     * - IllegalArgumentException：Token为空
     *
     * @param token JWT Token
     * @return Claims对象（包含载荷信息），解析失败返回null
     */
    private Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())    // 设置验证用的密钥
                    .build()
                    .parseSignedClaims(token)       // 解析并验证签名
                    .getPayload();                  // 获取载荷
        } catch (ExpiredJwtException e) {
            log.warn("JWT Token已过期: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("JWT Token格式错误: {}", e.getMessage());
        } catch (SecurityException e) {
            log.warn("JWT Token签名无效: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT Token为空: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 获取签名密钥
     *
     * 【密钥说明】
     * HMAC-SHA256算法要求密钥长度至少256位（32字节）
     * 这里将配置文件中的字符串转换为SecretKey对象
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
