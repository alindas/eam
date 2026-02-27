package com.eam.system.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 资产报表统计VO
 *
 * 【报表模块的设计思路】
 * 报表不需要新建数据库表，它是对已有数据的聚合分析。
 * 通过SQL分组查询或Java层面统计，得出有价值的分析数据。
 *
 * 本VO用于前端展示资产相关的统计图表：
 * - 卡片指标：总数、总价值、平均成新率
 * - 饼图：按状态/类别分布
 * - 折线图：折旧趋势
 * - 列表：即将到期/异常资产
 */
@Data
public class AssetReportVO {

    // ===== 概览指标（Dashboard卡片） =====

    /** 资产总数 */
    private Long totalCount;

    /** 在用数量 */
    private Long activeCount;

    /** 闲置数量 */
    private Long idleCount;

    /** 维修中数量 */
    private Long repairingCount;

    /** 已报废数量 */
    private Long scrappedCount;

    /** 资产原值总计 */
    private BigDecimal totalOriginalValue;

    /** 资产净值总计 */
    private BigDecimal totalCurrentValue;

    /** 平均成新率（%） */
    private BigDecimal avgNewRate;

    // ===== 分布统计（饼图/柱状图） =====

    /** 按状态分布（如：{"在用":30, "闲置":5, "维修中":2, "已报废":10}） */
    private List<Map<String, Object>> statusDistribution;

    /** 按类别分布 */
    private List<Map<String, Object>> categoryDistribution;

    /** 按部门分布 */
    private List<Map<String, Object>> deptDistribution;

    // ===== 预警信息 =====

    /** 质保即将到期的资产数量 */
    private Long warrantyExpiringCount;

    /** 超期服役的资产数量 */
    private Long overdueCount;

    /** 本月新增资产数 */
    private Long monthlyNewCount;

    /** 本月报废资产数 */
    private Long monthlyScrappedCount;
}
