package com.eam.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 菜单请求DTO
 */
@Data
public class MenuDTO {

    private Long menuId;

    @NotBlank(message = "菜单名称不能为空")
    private String menuName;

    /** 父菜单ID */
    private Long parentId;

    /** 显示顺序 */
    private Integer orderNum;

    /** 路由地址 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 菜单类型（M目录 C菜单 F按钮） */
    @NotBlank(message = "菜单类型不能为空")
    private String menuType;

    /** 权限标识 */
    private String perms;

    /** 菜单图标 */
    private String icon;

    /** 是否可见 */
    private String visible;

    /** 状态 */
    private String status;

    private String remark;
}
