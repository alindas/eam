package com.eam.system.vo;

import lombok.Data;

/**
 * 角色响应VO
 */
@Data
public class RoleVO {

    private Long roleId;
    private String roleName;
    private String roleKey;
    private Integer orderNum;
    private String dataScope;
    private String status;
    private String remark;
}
