package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 角色请求DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RoleDTO extends PageQuery {

    private Long roleId;

    @NotBlank(message = "角色名称不能为空")
    private String roleName;

    @NotBlank(message = "角色权限标识不能为空")
    private String roleKey;

    private Integer orderNum;

    /** 数据权限范围 */
    private String dataScope;

    private String status;

    /** 菜单ID列表（分配权限时使用） */
    private List<Long> menuIds;

    private String remark;
}
