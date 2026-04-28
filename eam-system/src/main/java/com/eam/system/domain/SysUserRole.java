package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户-角色关联实体类 - 对应 sys_user_role 表
 *
 * 【多对多关系的实现】
 * 在关系型数据库中，多对多关系需要通过"中间表"来实现。
 *
 * 用户表 ←→ 用户角色表 ←→ 角色表
 *  1:N        N:1
 *
 * 例如：
 * user_id=1, role_id=1 → 用户1拥有角色1
 * user_id=1, role_id=2 → 用户1同时拥有角色2
 *
 * @AllArgsConstructor - Lombok：生成全参数构造方法
 * @NoArgsConstructor  - Lombok：生成无参数构造方法
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_user_role")
public class SysUserRole {

    /** 用户ID */
    private Long userId;

    /** 角色ID */
    private Long roleId;
}
