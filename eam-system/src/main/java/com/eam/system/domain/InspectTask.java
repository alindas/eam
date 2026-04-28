package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 点检任务实体类 - 对应 inspect_task 表
 *
 * 【任务从哪来？】
 * 点检任务有两个来源：
 * 1. 计划自动生成：定时任务根据点检计划自动创建
 * 2. 手动创建：管理员临时安排的点检任务
 *
 * 【任务状态流转】
 * 待执行(0) → 执行中(1) → 已完成(2)
 *                ↗
 * 待执行(0) → 已超期(3)（超过计划截止时间）
 *
 * 待执行(0) → 已取消(4)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inspect_task")
public class InspectTask extends BaseEntity {

    /** 任务ID */
    @TableId(value = "task_id", type = IdType.AUTO)
    private Long taskId;

    /** 任务编码 */
    private String taskCode;

    /** 任务名称 */
    private String taskName;

    /** 来源计划ID */
    private Long planId;

    /** 点检标准ID */
    private Long standardId;

    /** 资产ID */
    private Long assetId;

    /** 资产编码（冗余） */
    private String assetCode;

    /** 资产名称（冗余） */
    private String assetName;

    /** 指派执行人ID */
    private Long assignUserId;

    /** 执行人姓名（冗余） */
    private String assignUserName;

    /** 计划开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime planStartTime;

    /** 计划截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime planEndTime;

    /** 实际开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualStartTime;

    /** 实际完成时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualEndTime;

    /** 任务状态（0待执行 1执行中 2已完成 3已超期 4已取消） */
    private String status;

    /** 任务类型（0计划任务 1临时任务） */
    private String taskType;

    /** 点检结果（0正常 1异常） */
    private String result;
}
