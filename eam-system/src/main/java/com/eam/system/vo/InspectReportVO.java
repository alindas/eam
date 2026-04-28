package com.eam.system.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 点检数据分析VO
 *
 * 点检数据分析帮助管理者了解：
 * 1. 点检执行情况（完成率、及时率）
 * 2. 设备健康状况（异常发现率）
 * 3. 人员工作量分析
 */
@Data
public class InspectReportVO {

    // ===== 执行概览 =====

    /** 任务总数 */
    private Long totalTaskCount;

    /** 已完成任务数 */
    private Long completedTaskCount;

    /** 超期任务数 */
    private Long overdueTaskCount;

    /** 待执行任务数 */
    private Long pendingTaskCount;

    /** 完成率（%） */
    private BigDecimal completionRate;

    /** 及时率（%） */
    private BigDecimal onTimeRate;

    // ===== 异常分析 =====

    /** 异常发现次数 */
    private Long abnormalCount;

    /** 严重异常次数 */
    private Long criticalAbnormalCount;

    /** 异常发现率（%） */
    private BigDecimal abnormalRate;

    /** 按设备的异常次数排名 */
    private List<Map<String, Object>> abnormalByAsset;

    /** 按异常类型分布 */
    private List<Map<String, Object>> abnormalTypeDistribution;

    // ===== 趋势数据（折线图） =====

    /** 月度点检完成趋势（近12个月） */
    private List<Map<String, Object>> monthlyCompletionTrend;

    /** 月度异常趋势（近12个月） */
    private List<Map<String, Object>> monthlyAbnormalTrend;

    // ===== 人员统计 =====

    /** 按人员的任务完成量排名 */
    private List<Map<String, Object>> taskCountByUser;
}
