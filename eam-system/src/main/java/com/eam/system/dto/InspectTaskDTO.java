package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 点检任务DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InspectTaskDTO extends PageQuery {

    /** 任务ID */
    private Long taskId;

    /** 任务名称 */
    private String taskName;

    /** 点检标准ID */
    @NotNull(message = "点检标准不能为空")
    private Long standardId;

    /** 资产ID */
    @NotNull(message = "资产ID不能为空")
    private Long assetId;

    /** 执行人ID */
    private Long assignUserId;

    /** 计划开始时间 */
    private LocalDateTime planStartTime;

    /** 计划截止时间 */
    private LocalDateTime planEndTime;

    /** 任务状态（查询条件） */
    private String status;

    /** 任务类型 */
    private String taskType;

    /** 备注 */
    private String remark;
}
