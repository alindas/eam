package com.eam.framework.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.eam.framework.security.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;

/**
 * MyBatis Plus 配置类
 *
 * 【MyBatis Plus简介】
 * MyBatis Plus是MyBatis的增强工具，核心理念是"只做增强不做改变"。
 * 它提供了：
 * 1. 通用CRUD方法（不用写简单的SQL）
 * 2. 条件构造器（链式编程写查询条件）
 * 3. 分页插件（自动处理分页查询）
 * 4. 自动填充（自动填充创建时间、更新时间等公共字段）
 * 5. 逻辑删除（自动处理软删除）
 *
 * 【@MapperScan注解】
 * 告诉MyBatis Plus去哪里扫描Mapper接口。
 * "com.eam.**.mapper" 表示扫描com.eam下所有模块的mapper包。
 * ** 是通配符，匹配任意层级的包名。
 */
@Slf4j
@Configuration
@MapperScan("com.eam.**.mapper")
public class MyBatisPlusConfig {

    /**
     * MyBatis Plus 插件配置
     *
     * 【分页插件】
     * MyBatis Plus的分页功能需要通过插件实现。
     * 分页插件会自动在SQL后面拼接 LIMIT 语句：
     * 原始SQL：SELECT * FROM sys_user
     * 加上分页：SELECT * FROM sys_user LIMIT 0, 10
     *
     * 使用方式：
     * Page<User> page = new Page<>(1, 10);  // 第1页，每页10条
     * userMapper.selectPage(page, queryWrapper);
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 添加分页插件，指定数据库类型为MySQL
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

    /**
     * 自动填充处理器
     *
     * 【自动填充的作用】
     * 在BaseEntity中，我们用 @TableField(fill = FieldFill.INSERT) 标记了公共字段。
     * 当执行INSERT或UPDATE操作时，MyBatis Plus会自动调用这个处理器来填充字段值。
     *
     * 好处：不用在每个Service方法中手动设置createTime、updateTime等字段
     */
    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {

            /**
             * 插入数据时自动填充
             * 当执行 mapper.insert(entity) 时自动调用
             */
            @Override
            public void insertFill(MetaObject metaObject) {
                // 填充创建时间为当前时间
                this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
                // 填充更新时间为当前时间
                this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
                // 填充创建者为当前登录用户的用户名
                this.strictInsertFill(metaObject, "createBy", String.class, getCurrentUsername());
                // 填充更新者
                this.strictInsertFill(metaObject, "updateBy", String.class, getCurrentUsername());
            }

            /**
             * 更新数据时自动填充
             * 当执行 mapper.updateById(entity) 时自动调用
             */
            @Override
            public void updateFill(MetaObject metaObject) {
                // 更新时间设为当前时间
                this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
                // 更新者设为当前登录用户
                this.strictUpdateFill(metaObject, "updateBy", String.class, getCurrentUsername());
            }

            /**
             * 获取当前登录用户的用户名
             * 从Spring Security的上下文中获取
             */
            private String getCurrentUsername() {
                try {
                    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                    if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
                        return loginUser.getUsername();
                    }
                } catch (Exception e) {
                    log.debug("获取当前用户信息失败: {}", e.getMessage());
                }
                return "system"; // 如果获取不到（比如系统任务），默认为"system"
            }
        };
    }
}
