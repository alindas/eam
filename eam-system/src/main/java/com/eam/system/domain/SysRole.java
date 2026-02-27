package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色实体类 - 对应 sys_role 表
 *
 * 【RBAC权限模型】
 * RBAC（Role-Based Access Control）基于角色的访问控制：
 * - 用户 → 角色 → 权限（菜单/按钮）
 * - 一个用户可以有多个角色（多对多关系，通过 sys_user_role 中间表关联）
 * - 一个角色可以有多个权限（多对多关系，通过 sys_role_menu 中间表关联）
 *
 * 例如：
 * 张三（用户） → 资产管理员（角色） → 资产查看、资产新增、资产修改（权限）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {

    @TableId(value = "role_id", type = IdType.AUTO)
    private Long roleId;

    /** 角色名称（如：系统管理员、资产管理员） */
    private String roleName;

    /** 角色权限字符标识（如：admin、asset_manager） */
    private String roleKey;

    /** 显示顺序 */
    private Integer orderNum;

    /** 数据权限范围（1全部 2自定义 3本部门 4本部门及以下） */
    private String dataScope;

    /** 状态（0正常 1停用） */
    private String status;
}
