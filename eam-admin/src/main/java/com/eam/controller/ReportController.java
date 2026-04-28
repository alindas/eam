package com.eam.controller;

import com.eam.common.core.Result;
import com.eam.system.service.IReportService;
import com.eam.system.vo.AssetReportVO;
import com.eam.system.vo.InspectReportVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 报表分析控制器
 *
 * 【报表接口特点】
 * 1. 只有 GET 请求（只读操作）
 * 2. 返回结构化统计数据，前端用图表库渲染
 * 3. 不需要分页，因为返回的是聚合后的数据
 *
 * 【前端如何使用这些数据？】
 * 前端通常使用 ECharts 图表库：
 * - statusDistribution → 饼图
 * - depreciationTrend  → 折线图
 * - healthRanking      → 排行榜/柱状图
 */
@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
public class ReportController {

    private final IReportService reportService;

    /**
     * 获取资产统计报表
     * GET /api/report/asset
     *
     * 包含：资产概览、分布统计、预警信息
     * 前端Dashboard首页主要数据来源
     */
    @GetMapping("/asset")
    @PreAuthorize("hasAuthority('report:asset:view')")
    public Result<AssetReportVO> assetReport() {
        return Result.success(reportService.getAssetReport());
    }

    /**
     * 获取折旧趋势数据
     * GET /api/report/depreciation?months=12
     *
     * 返回近N个月的折旧总额变化趋势
     */
    @GetMapping("/depreciation")
    @PreAuthorize("hasAuthority('report:asset:view')")
    public Result<List<Map<String, Object>>> depreciationTrend(
            @RequestParam(defaultValue = "12") int months) {
        return Result.success(reportService.getDepreciationTrend(months));
    }

    /**
     * 获取点检分析报表
     * GET /api/report/inspect
     *
     * 包含：执行概览、异常分析、月度趋势、人员统计
     */
    @GetMapping("/inspect")
    @PreAuthorize("hasAuthority('report:inspect:view')")
    public Result<InspectReportVO> inspectReport() {
        return Result.success(reportService.getInspectReport());
    }

    /**
     * 获取设备健康度排名
     * GET /api/report/health?top=10
     *
     * 基于点检异常和维修次数综合评估设备健康分，
     * 返回健康分最低的N台设备。
     */
    @GetMapping("/health")
    @PreAuthorize("hasAuthority('report:asset:view')")
    public Result<List<Map<String, Object>>> healthRanking(
            @RequestParam(defaultValue = "10") int top) {
        return Result.success(reportService.getAssetHealthRanking(top));
    }
}
