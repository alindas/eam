package com.eam.common.annotation;

import java.lang.annotation.*;

/**
 * 自定义操作日志注解
 *
 * 【注解（Annotation）是什么？】
 * 注解是Java的一种"元数据"，它本身不会影响程序运行，
 * 但可以被框架或工具读取，从而执行某些操作。
 *
 * 例如：@Override 告诉编译器这个方法是重写父类的
 *       @Data 告诉Lombok生成getter/setter
 *       @Log 告诉我们的AOP切面要记录操作日志
 *
 * 【自定义注解的使用方式】
 * 在Controller方法上标注：
 * @Log(title = "用户管理", businessType = Constants.BUSINESS_TYPE_INSERT)
 * public Result<Void> addUser(...) { ... }
 *
 * AOP切面会自动拦截标注了@Log的方法，记录操作日志到数据库
 *
 * 【元注解说明】
 * @Target(ElementType.METHOD) - 这个注解只能用在方法上
 * @Retention(RetentionPolicy.RUNTIME) - 注解在运行时仍然可用（可被反射读取）
 * @Documented - 在生成JavaDoc时包含此注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    /**
     * 操作模块名称
     * 例如："用户管理"、"角色管理"、"资产管理"
     */
    String title() default "";

    /**
     * 业务操作类型
     * 使用Constants中定义的常量：
     * 0=查询 1=新增 2=修改 3=删除 4=导出
     */
    int businessType() default 0;

    /**
     * 是否保存请求参数
     * 某些接口参数可能包含敏感信息（如密码），不需要记录
     */
    boolean isSaveRequestData() default true;

    /**
     * 是否保存响应数据
     * 响应数据可能很大，按需决定是否记录
     */
    boolean isSaveResponseData() default true;
}
