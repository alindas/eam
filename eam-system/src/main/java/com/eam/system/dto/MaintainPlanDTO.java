package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 维保计划查询/新增/修改 DTO
 *
 * 【维保计划的操作流程】
 * 1. 新增计划：指定资产、维保类型、周期，系统自动计算下次维保时间
 * 2. 执行维保后：更新 lastMaintainTime，系统重新计算 nextMaintainTime
 * 3. 停用计划：不再触发维保提醒
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MaintainPlanDTO extends PageQuery {

    /** 计划ID（修改时传入） */
    private Long planId;

    /** 计划编号 */
    private String planCode;

    /** 计划名称 */
    private String planName;

    /** 关联资产ID */
    private Long assetId;

    /** 维保类型（查询条件/新增修改） */
    private String maintainType;

    /** 周期类型（day/week/month/quarter/year） */
    private String cycleType;

    /** 周期值 */
    private Integer cycleValue;

    /** 维保内容 */
    private String maintainContent;

    /** 预计工时 */
    private BigDecimal estimatedHours;

    /** 预计费用 */
    private BigDecimal estimatedCost;

    /** 责任人ID */
    private Long responsibleId;

    /** 责任人姓名 */
    private String responsibleName;

    /** 状态（查询条件） */
    private String status;

    /** 备注 */
    private String remark;
}
