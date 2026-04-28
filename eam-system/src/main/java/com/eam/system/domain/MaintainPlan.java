package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 预防性维保计划实体类 - 对应数据库中的 maintain_plan 表
 *
 * 【预防性维护 vs 故障性维修】
 * - 故障性维修（Corrective Maintenance）：设备坏了才修，是被动的
 * - 预防性维护（Preventive Maintenance）：按照预设的周期定期维保，主动预防故障
 *
 * 预防性维保的优势：
 * 1. 减少突发故障导致的停产损失
 * 2. 延长设备使用寿命
 * 3. 降低总体维修成本
 * 4. 提高设备可靠性和安全性
 *
 * 【维保计划的工作流程】
 * 1. 创建计划：为某台资产制定维保计划（如"每3个月更换润滑油"）
 * 2. 系统自动计算 nextMaintainTime（下次维保时间）
 * 3. 到期后，系统可自动生成维修工单（或发送提醒通知）
 * 4. 维修完成后，更新 lastMaintainTime 并重新计算下次时间
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("maintain_plan")
public class MaintainPlan extends BaseEntity {

    /** 计划ID（主键，自增） */
    @TableId(value = "plan_id", type = IdType.AUTO)
    private Long planId;

    /** 计划编号（唯一，如 MP-2024-0001） */
    private String planCode;

    /** 计划名称（如"CNC加工中心季度保养"） */
    private String planName;

    /** 关联资产ID */
    private Long assetId;

    /** 资产编码（冗余字段） */
    private String assetCode;

    /** 资产名称（冗余字段） */
    private String assetName;

    /**
     * 维保类型（1保养 2维修 3润滑 4校准 5更换）
     * 不同类型的维保内容和周期通常不同
     */
    private String maintainType;

    /**
     * 周期类型（day天 week周 month月 quarter季 year年）
     *
     * 【枚举值为什么用英文字符串而不是数字？】
     * 因为 day/week/month 等语义非常明确，便于代码中使用。
     * 比如在 switch 语句中：case "day" 比 case "1" 可读性更强。
     */
    private String cycleType;

    /**
     * 周期值
     * 与 cycleType 配合使用，例如：
     * cycleType=month, cycleValue=3 → 每3个月执行一次
     * cycleType=week, cycleValue=1  → 每1周执行一次
     */
    private Integer cycleValue;

    /** 维保内容（详细的维保操作步骤和要求） */
    private String maintainContent;

    /** 预计工时（小时） */
    private BigDecimal estimatedHours;

    /** 预计费用 */
    private BigDecimal estimatedCost;

    /** 责任人ID */
    private Long responsibleId;

    /** 责任人姓名（冗余字段） */
    private String responsibleName;

    /**
     * 上次维保时间
     *
     * 【@JsonFormat 注解回顾】
     * 指定 JSON 序列化/反序列化时的日期时间格式。
     * 不加此注解，LocalDateTime 默认输出为 [2024,1,15,10,30,0] 数组格式。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastMaintainTime;

    /** 下次维保时间（系统根据上次时间+周期自动计算） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime nextMaintainTime;

    /** 状态（0启用 1停用） */
    private String status;
}
