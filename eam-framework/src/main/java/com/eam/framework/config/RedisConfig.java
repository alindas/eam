package com.eam.framework.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置类
 *
 * 【为什么需要配置？】
 * Spring Boot默认的RedisTemplate使用JDK序列化方式，
 * 存储到Redis中的Key和Value是乱码的二进制数据，不便于调试查看。
 *
 * 我们改用：
 * - Key：String序列化（人类可读）
 * - Value：Jackson JSON序列化（存储为JSON格式，可读且跨语言）
 *
 * 配置前Redis中的数据：\xac\xed\x00\x05t\x00\x05hello
 * 配置后Redis中的数据："hello"
 */
@Configuration
public class RedisConfig {

    /**
     * 配置RedisTemplate
     *
     * 【RedisTemplate】
     * Spring Data Redis提供的Redis操作模板类，
     * 封装了常用的Redis命令：
     * - opsForValue()：操作String类型（get/set）
     * - opsForHash()：操作Hash类型
     * - opsForList()：操作List类型
     * - opsForSet()：操作Set类型
     * - opsForZSet()：操作有序Set类型
     *
     * @param connectionFactory Redis连接工厂（Spring Boot自动配置）
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        // 设置Redis连接工厂
        template.setConnectionFactory(connectionFactory);

        // 配置JSON序列化器
        ObjectMapper objectMapper = new ObjectMapper();
        // 设置所有字段都可见（包括private字段）
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        // 启用类型信息，序列化时会在JSON中包含类名，反序列化时能还原为正确的类型
        objectMapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY
        );
        // 注册Java 8日期时间模块（支持LocalDateTime等）
        objectMapper.registerModule(new JavaTimeModule());

        // 创建JSON序列化器
        Jackson2JsonRedisSerializer<Object> jsonSerializer =
                new Jackson2JsonRedisSerializer<>(objectMapper, Object.class);

        // 设置Key的序列化方式为String
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);

        // 设置Value的序列化方式为JSON
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        // 初始化配置
        template.afterPropertiesSet();
        return template;
    }
}
