package com.eam.system.service;

import com.eam.system.vo.AssetReportVO;
import com.eam.system.vo.InspectReportVO;

import java.util.List;
import java.util.Map;

/**
 * 报表分析 Service接口
 *
 * 【报表模块设计理念】
 * 报表是"只读"的数据聚合分析，不涉及数据修改。
 * 它从各个业务表中查询、统计、汇总，生成可视化数据。
 *
 * 前端通常用 ECharts 图表库来渲染这些数据。
 */
public interface IReportService {

    /**
     * 获取资产统计报表
     * 包含：总体概览、分布统计、预警信息
     */
    AssetReportVO getAssetReport();

    /**
     * 获取资产折旧趋势（近N个月）
     * 用于折线图展示
     */
    List<Map<String, Object>> getDepreciationTrend(int months);

    /**
     * 获取点检分析报表
     * 包含：执行概览、异常分析、人员统计
     */
    InspectReportVO getInspectReport();

    /**
     * 获取设备健康度排名
     * 基于点检异常次数和维修次数综合评估
     */
    List<Map<String, Object>> getAssetHealthRanking(int top);
}
