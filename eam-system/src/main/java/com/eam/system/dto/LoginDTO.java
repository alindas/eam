package com.eam.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求DTO
 *
 * 【DTO（Data Transfer Object）是什么？】
 * DTO是数据传输对象，用于在不同层之间传递数据。
 *
 * 为什么不直接用实体类？
 * 1. 安全性：实体类包含所有字段（如密码），不应该直接暴露给前端
 * 2. 灵活性：请求参数和数据库字段不一定一一对应
 * 3. 校验：DTO可以加入参数校验注解
 *
 * 常见命名规范：
 * - XxxDTO：请求参数对象（前端传给后端）
 * - XxxVO：响应数据对象（后端返给前端）
 *
 * 【参数校验注解】
 * @NotBlank：字符串不能为null且不能为空字符串（trim后长度>0）
 * @NotNull：不能为null（用于对象类型）
 * @NotEmpty：不能为null且不能为空（用于集合、数组、字符串）
 * @Size(min=2, max=20)：字符串/集合长度限制
 * @Email：邮箱格式校验
 * @Pattern(regexp="...")：正则表达式校验
 */
@Data
public class LoginDTO {

    /**
     * 用户名
     * @NotBlank 校验规则：不能为空
     * message 属性：校验失败时的提示信息
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 密码 */
    @NotBlank(message = "密码不能为空")
    private String password;
}
