package com.eam.framework.security;

import com.eam.common.constant.Constants;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 登录用户信息（Spring Security的用户模型）
 *
 * 【UserDetails接口】
 * Spring Security框架要求用户信息必须实现UserDetails接口。
 * 这个接口定义了获取用户名、密码、权限等方法。
 * 当用户登录时，Security会调用这些方法进行认证。
 *
 * 【Spring Security认证流程简述】
 * 1. 用户提交用户名和密码
 * 2. Security调用UserDetailsService.loadUserByUsername()加载用户信息
 * 3. Security比较密码是否正确
 * 4. 认证成功后，将LoginUser存入SecurityContext（安全上下文）
 * 5. 后续请求通过JWT Token识别用户，并从Redis中恢复LoginUser
 */
@Data
public class LoginUser implements UserDetails {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 密码（加密后的） */
    private String password;

    /** 部门ID */
    private Long deptId;

    /** 用户昵称 */
    private String nickname;

    /**
     * 权限标识集合
     * 存储的是类似 "system:user:list"、"system:role:add" 的权限字符串
     * 这些权限来源于 sys_menu 表的 perms 字段
     */
    private Set<String> permissions;

    /**
     * 角色Key集合
     * 存储的是类似 "admin"、"asset_manager" 的角色标识
     */
    private Set<String> roleKeys;

    /**
     * 获取用户的权限列表
     *
     * 【GrantedAuthority】
     * Spring Security中表示"已授予的权限"的接口
     * SimpleGrantedAuthority是它的简单实现
     *
     * 【Stream API】
     * Java 8引入的流式处理API，用于集合的链式操作：
     * .stream()     - 将集合转为流
     * .map(...)     - 对每个元素进行转换
     * .collect(...) - 将流收集为新的集合
     */
    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (permissions == null) {
            return List.of(); // 返回空列表（Java 9+ 的写法）
        }
        return permissions.stream()
                .map(SimpleGrantedAuthority::new)  // 方法引用，等价于 perm -> new SimpleGrantedAuthority(perm)
                .collect(Collectors.toList());
    }

    @Override
    @JsonIgnore
    public String getPassword() {
        return this.password;
    }

    @Override
    @JsonIgnore
    public String getUsername() {
        return this.username;
    }

    /**
     * 账户是否未过期（true=未过期）
     * 本系统不需要账户过期功能，直接返回true
     */
    @Override
    @JsonIgnore
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * 账户是否未锁定（true=未锁定）
     */
    @Override
    @JsonIgnore
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * 凭证（密码）是否未过期（true=未过期）
     */
    @Override
    @JsonIgnore
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * 用户是否可用（true=可用）
     */
    @Override
    @JsonIgnore
    public boolean isEnabled() {
        return true;
    }

    /**
     * 判断是否是超级管理员
     * 超级管理员拥有所有权限，不需要逐一判断
     */
    @JsonIgnore
    public boolean isAdmin() {
        return Constants.SUPER_ADMIN_ID.equals(this.userId);
    }
}
