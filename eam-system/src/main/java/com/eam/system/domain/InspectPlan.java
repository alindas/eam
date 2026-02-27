package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 点检计划实体类 - 对应 inspect_plan 表
 *
 * 【点检计划是什么？】
 * 点检计划定义了"什么时候、谁、按什么标准、对哪台设备做点检"。
 * 系统根据计划自动生成点检任务。
 *
 * 例如：
 * 计划名：数控机床A每日点检
 * 标准：数控机床日常点检标准
 * 周期：每天
 * 执行人：张三
 * 执行时间：08:00
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inspect_plan")
public class InspectPlan extends BaseEntity {

    /** 计划ID */
    @TableId(value = "plan_id", type = IdType.AUTO)
    private Long planId;

    /** 计划编码 */
    private String planCode;

    /** 计划名称 */
    private String planName;

    /** 关联的点检标准ID */
    private Long standardId;

    /** 指定资产ID */
    private Long assetId;

    /** 周期类型（daily/weekly/monthly/quarterly/yearly） */
    private String cycleType;

    /** 周期值（每N天/周/月） */
    private Integer cycleValue;

    /** 执行时间（如 08:00） */
    private String executeTime;

    /** 执行日（周几/每月几号，JSON格式） */
    private String executeDay;

    /** 指派执行人ID */
    private Long assignUserId;

    /** 指派部门ID */
    private Long assignDeptId;

    /** 计划开始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    /** 计划结束日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    /** 状态（0正常 1停用） */
    private String status;

    /** 上次执行时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastExecuteTime;

    /** 下次执行时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime nextExecuteTime;
}
