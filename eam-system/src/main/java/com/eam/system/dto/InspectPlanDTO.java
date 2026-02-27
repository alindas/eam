package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 点检计划DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InspectPlanDTO extends PageQuery {

    /** 计划ID */
    private Long planId;

    /** 计划编码 */
    private String planCode;

    /** 计划名称 */
    private String planName;

    /** 点检标准ID */
    @NotNull(message = "点检标准不能为空")
    private Long standardId;

    /** 资产ID */
    private Long assetId;

    /** 周期类型 */
    private String cycleType;

    /** 周期值 */
    private Integer cycleValue;

    /** 执行时间 */
    private String executeTime;

    /** 执行日 */
    private String executeDay;

    /** 执行人ID */
    private Long assignUserId;

    /** 指派部门ID */
    private Long assignDeptId;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;

    /** 状态 */
    private String status;

    /** 备注 */
    private String remark;
}
