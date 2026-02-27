package com.eam.system.vo;

import lombok.Data;

import java.util.Set;

/**
 * 登录响应VO
 *
 * 【VO（View Object / Value Object）】
 * 视图对象，用于返回给前端展示的数据。
 * 只包含前端需要的字段，不暴露敏感信息（如密码）。
 */
@Data
public class LoginVO {

    /** JWT Token */
    private String token;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;

    /** 角色标识集合 */
    private Set<String> roles;

    /** 权限标识集合 */
    private Set<String> permissions;
}
