package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 菜单权限实体类 - 对应 sys_menu 表
 *
 * 【菜单表的设计思想】
 * 这张表同时管理三种类型的数据：
 * 1. 目录（M）：菜单的分组容器，如"系统管理"
 * 2. 菜单（C）：可点击的页面入口，如"用户管理"
 * 3. 按钮（F）：页面上的操作按钮，如"新增用户"按钮
 *
 * 通过 parent_id 形成树形结构：
 * 系统管理(M)
 * ├── 用户管理(C)
 * │   ├── 用户查询(F)
 * │   ├── 用户新增(F)
 * │   ├── 用户修改(F)
 * │   └── 用户删除(F)
 * ├── 角色管理(C)
 * └── 菜单管理(C)
 *
 * 【为什么不继承BaseEntity？】
 * 因为菜单表没有del_flag（逻辑删除）字段，
 * 菜单删除是物理删除（直接从数据库中删除）
 */
@Data
@TableName("sys_menu")
public class SysMenu {

    @TableId(value = "menu_id", type = IdType.AUTO)
    private Long menuId;

    /** 菜单名称 */
    private String menuName;

    /** 父菜单ID（0表示顶级菜单） */
    private Long parentId;

    /** 显示顺序 */
    private Integer orderNum;

    /** 路由地址（前端路由路径） */
    private String path;

    /** 组件路径（前端Vue组件路径） */
    private String component;

    /** 菜单类型（M目录 C菜单 F按钮） */
    private String menuType;

    /**
     * 权限标识字符串
     * 格式约定：模块:实体:操作
     * 例如：system:user:list, system:user:add, asset:info:export
     *
     * 这个字符串会和Spring Security的@PreAuthorize注解配合使用
     */
    private String perms;

    /** 菜单图标 */
    private String icon;

    /** 是否可见（0可见 1隐藏） */
    private String visible;

    /** 状态（0正常 1停用） */
    private String status;

    private String createBy;
    private LocalDateTime createTime;
    private String updateBy;
    private LocalDateTime updateTime;
    private String remark;
}
