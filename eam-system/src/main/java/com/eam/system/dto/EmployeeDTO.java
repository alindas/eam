package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 员工请求DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EmployeeDTO extends PageQuery {

    private Long employeeId;
    private Long userId;
    private Long deptId;

    @NotBlank(message = "员工姓名不能为空")
    private String empName;

    private String empCode;
    private String position;
    private String phone;
    private String email;

    /** 技能标签（逗号分隔） */
    private String skillTags;

    private String status;
    private String remark;
}
