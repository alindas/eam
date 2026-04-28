package com.eam.system.vo;

import lombok.Data;

import java.util.List;

/**
 * 菜单树形响应VO
 *
 * 【树形结构VO】
 * 前端需要的菜单数据是树形结构（嵌套的JSON），
 * 而数据库中存储的是扁平结构（每行一条记录）。
 *
 * 后端需要将扁平数据转换为树形结构：
 * 数据库（扁平）：
 * { id:1, parentId:0, name:"系统管理" }
 * { id:100, parentId:1, name:"用户管理" }
 *
 * 返回给前端（树形）：
 * { id:1, name:"系统管理", children: [
 *     { id:100, name:"用户管理", children: [...] }
 * ]}
 */
@Data
public class MenuVO {

    private Long menuId;
    private String menuName;
    private Long parentId;
    private Integer orderNum;
    private String path;
    private String component;
    private String menuType;
    private String perms;
    private String icon;
    private String visible;
    private String status;

    /** 子菜单列表（树形结构的关键字段） */
    private List<MenuVO> children;
}
