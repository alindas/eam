package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门请求DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DeptDTO extends PageQuery {

    private Long deptId;

    /** 父部门ID */
    private Long parentId;

    @NotBlank(message = "部门名称不能为空")
    private String deptName;

    private String leader;
    private String phone;
    private String email;
    private Integer orderNum;
    private String status;
    private String remark;
}
