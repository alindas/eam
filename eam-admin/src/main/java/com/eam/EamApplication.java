package com.eam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * EAM智维管理系统 - 应用启动类
 *
 * 【@SpringBootApplication 注解详解】
 * 这是一个组合注解（即一个注解包含多个注解的功能），等价于同时使用：
 * 1. @SpringBootConfiguration - 标识这是一个Spring Boot配置类
 * 2. @EnableAutoConfiguration - 开启自动配置（Spring Boot的核心特性）
 *    Spring Boot会根据你引入的依赖自动配置相应的功能
 *    例如：引入了spring-boot-starter-web，就自动配置Tomcat和Spring MVC
 * 3. @ComponentScan - 组件扫描，自动发现和注册Spring Bean
 *    默认扫描启动类所在包（com.eam）及其所有子包
 *    所以我们的代码都放在com.eam.xxx包下，就能被自动发现
 *
 * 【@EnableScheduling 注解】
 * 开启定时任务支持，后续用于：
 * - 自动生成点检任务
 * - 资产折旧定时计算
 * - 预警检查等
 */
@SpringBootApplication
@EnableScheduling
public class EamApplication {

    /**
     * Java程序的入口方法
     * SpringApplication.run() 会启动Spring Boot应用：
     * 1. 创建Spring容器（ApplicationContext）
     * 2. 执行自动配置
     * 3. 启动内嵌的Tomcat服务器
     * 4. 初始化所有Spring Bean
     *
     * @param args 命令行参数，可以用来覆盖配置
     *             例如：java -jar app.jar --server.port=9090
     */
    public static void main(String[] args) {
        SpringApplication.run(EamApplication.class, args);
        System.out.println("========================================");
        System.out.println("  EAM智维管理系统启动成功！");
        System.out.println("  访问地址：http://localhost:8080");
        System.out.println("========================================");
    }
}
