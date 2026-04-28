package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eam.system.domain.*;
import com.eam.system.mapper.*;
import com.eam.system.service.IReportService;
import com.eam.system.vo.AssetReportVO;
import com.eam.system.vo.InspectReportVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报表分析 Service实现类
 *
 * 【实现方式说明】
 * 本实现使用Java内存统计的方式来生成报表数据。
 * 优点：实现简单，不需要编写复杂SQL
 * 缺点：数据量大时性能较差
 *
 * 【生产环境优化建议】
 * 1. 将统计查询改为原生SQL（GROUP BY + 聚合函数）
 * 2. 使用缓存（Redis）缓存报表结果，设置过期时间
 * 3. 对于大数据量场景，考虑使用预计算+定时刷新的方式
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements IReportService {

    private final AssetInfoMapper assetInfoMapper;
    private final AssetDepreciationMapper depreciationMapper;
    private final InspectTaskMapper taskMapper;
    private final InspectRecordMapper recordMapper;
    private final AssetRepairMapper repairMapper;
    private final SysDeptMapper deptMapper;

    @Override
    public AssetReportVO getAssetReport() {
        AssetReportVO report = new AssetReportVO();

        // 1. 查询所有未删除的资产
        List<AssetInfo> allAssets = assetInfoMapper.selectList(new LambdaQueryWrapper<>());

        // 2. 基础计数
        report.setTotalCount((long) allAssets.size());
        report.setActiveCount(allAssets.stream().filter(a -> "1".equals(a.getAssetStatus())).count());
        report.setIdleCount(allAssets.stream().filter(a -> "2".equals(a.getAssetStatus())).count());
        report.setRepairingCount(allAssets.stream().filter(a -> "3".equals(a.getAssetStatus())).count());
        report.setScrappedCount(allAssets.stream().filter(a -> "4".equals(a.getAssetStatus())).count());

        // 3. 财务汇总
        BigDecimal totalOriginal = allAssets.stream()
                .map(a -> a.getOriginalValue() != null ? a.getOriginalValue() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCurrent = allAssets.stream()
                .map(a -> a.getCurrentValue() != null ? a.getCurrentValue() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.setTotalOriginalValue(totalOriginal);
        report.setTotalCurrentValue(totalCurrent);

        // 平均成新率 = 总净值 / 总原值 * 100
        if (totalOriginal.compareTo(BigDecimal.ZERO) > 0) {
            report.setAvgNewRate(totalCurrent.divide(totalOriginal, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP));
        }

        // 4. 按状态分布
        Map<String, Long> statusMap = allAssets.stream()
                .collect(Collectors.groupingBy(a -> getStatusName(a.getAssetStatus()), Collectors.counting()));
        report.setStatusDistribution(mapToList(statusMap));

        // 5. 按类别分布
        Map<String, Long> categoryMap = allAssets.stream()
                .filter(a -> a.getAssetCategory() != null)
                .collect(Collectors.groupingBy(AssetInfo::getAssetCategory, Collectors.counting()));
        report.setCategoryDistribution(mapToList(categoryMap));

        // 6. 按部门分布
        Map<Long, Long> deptIdMap = allAssets.stream()
                .filter(a -> a.getDeptId() != null)
                .collect(Collectors.groupingBy(AssetInfo::getDeptId, Collectors.counting()));
        List<Map<String, Object>> deptDist = new ArrayList<>();
        deptIdMap.forEach((deptId, count) -> {
            Map<String, Object> item = new HashMap<>();
            SysDept dept = deptMapper.selectById(deptId);
            item.put("name", dept != null ? dept.getDeptName() : "未知部门");
            item.put("value", count);
            deptDist.add(item);
        });
        report.setDeptDistribution(deptDist);

        // 7. 预警信息
        LocalDate now = LocalDate.now();
        // 质保即将到期（30天内）
        long warrantyExpiring = allAssets.stream()
                .filter(a -> a.getWarrantyEndDate() != null)
                .filter(a -> {
                    long days = ChronoUnit.DAYS.between(now, a.getWarrantyEndDate());
                    return days >= 0 && days <= 30;
                })
                .count();
        report.setWarrantyExpiringCount(warrantyExpiring);

        // 超期服役
        long overdue = allAssets.stream()
                .filter(a -> a.getStartUseDate() != null && a.getUsefulLife() != null)
                .filter(a -> ChronoUnit.YEARS.between(a.getStartUseDate(), now) > a.getUsefulLife())
                .count();
        report.setOverdueCount(overdue);

        // 本月新增/报废
        LocalDateTime monthStart = now.withDayOfMonth(1).atStartOfDay();
        report.setMonthlyNewCount(allAssets.stream()
                .filter(a -> a.getCreateTime() != null && a.getCreateTime().isAfter(monthStart))
                .count());

        return report;
    }

    @Override
    public List<Map<String, Object>> getDepreciationTrend(int months) {
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate now = LocalDate.now();

        for (int i = months - 1; i >= 0; i--) {
            LocalDate targetDate = now.minusMonths(i);
            int year = targetDate.getYear();
            int month = targetDate.getMonthValue();

            LambdaQueryWrapper<AssetDepreciation> query = new LambdaQueryWrapper<>();
            query.eq(AssetDepreciation::getDepreciationYear, year);
            query.eq(AssetDepreciation::getDepreciationMonth, month);
            List<AssetDepreciation> records = depreciationMapper.selectList(query);

            BigDecimal totalDepreciation = records.stream()
                    .map(AssetDepreciation::getDepreciationAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Map<String, Object> item = new HashMap<>();
            item.put("period", year + "-" + String.format("%02d", month));
            item.put("amount", totalDepreciation);
            item.put("count", records.size());
            trend.add(item);
        }
        return trend;
    }

    @Override
    public InspectReportVO getInspectReport() {
        InspectReportVO report = new InspectReportVO();

        // 查询所有任务
        List<InspectTask> allTasks = taskMapper.selectList(new LambdaQueryWrapper<>());

        // 1. 执行概览
        report.setTotalTaskCount((long) allTasks.size());
        report.setCompletedTaskCount(allTasks.stream().filter(t -> "2".equals(t.getStatus())).count());
        report.setOverdueTaskCount(allTasks.stream().filter(t -> "3".equals(t.getStatus())).count());
        report.setPendingTaskCount(allTasks.stream().filter(t -> "0".equals(t.getStatus())).count());

        // 完成率
        if (!allTasks.isEmpty()) {
            BigDecimal completionRate = BigDecimal.valueOf(report.getCompletedTaskCount())
                    .divide(BigDecimal.valueOf(allTasks.size()), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
            report.setCompletionRate(completionRate);

            // 及时率 = 按时完成的 / 已完成的
            long onTimeCount = allTasks.stream()
                    .filter(t -> "2".equals(t.getStatus()))
                    .filter(t -> t.getActualEndTime() != null && t.getPlanEndTime() != null)
                    .filter(t -> !t.getActualEndTime().isAfter(t.getPlanEndTime()))
                    .count();
            if (report.getCompletedTaskCount() > 0) {
                report.setOnTimeRate(BigDecimal.valueOf(onTimeCount)
                        .divide(BigDecimal.valueOf(report.getCompletedTaskCount()), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP));
            }
        }

        // 2. 异常分析
        long abnormal = allTasks.stream().filter(t -> "1".equals(t.getResult())).count();
        report.setAbnormalCount(abnormal);

        List<InspectRecord> allRecords = recordMapper.selectList(new LambdaQueryWrapper<>());
        report.setCriticalAbnormalCount(allRecords.stream()
                .filter(r -> "2".equals(r.getResult())).count());

        if (report.getCompletedTaskCount() > 0) {
            report.setAbnormalRate(BigDecimal.valueOf(abnormal)
                    .divide(BigDecimal.valueOf(report.getCompletedTaskCount()), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP));
        }

        // 3. 按设备的异常次数排名
        Map<String, Long> abnormalByAsset = allTasks.stream()
                .filter(t -> "1".equals(t.getResult()))
                .filter(t -> t.getAssetName() != null)
                .collect(Collectors.groupingBy(InspectTask::getAssetName, Collectors.counting()));
        report.setAbnormalByAsset(abnormalByAsset.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("name", e.getKey());
                    m.put("value", e.getValue());
                    return m;
                })
                .collect(Collectors.toList()));

        // 4. 月度完成趋势（近12个月）
        LocalDate now = LocalDate.now();
        List<Map<String, Object>> monthlyTrend = new ArrayList<>();
        for (int i = 11; i >= 0; i--) {
            LocalDate target = now.minusMonths(i);
            String period = target.getYear() + "-" + String.format("%02d", target.getMonthValue());
            LocalDateTime monthStart = target.withDayOfMonth(1).atStartOfDay();
            LocalDateTime monthEnd = target.plusMonths(1).withDayOfMonth(1).atStartOfDay();

            long completed = allTasks.stream()
                    .filter(t -> "2".equals(t.getStatus()))
                    .filter(t -> t.getActualEndTime() != null)
                    .filter(t -> !t.getActualEndTime().isBefore(monthStart) && t.getActualEndTime().isBefore(monthEnd))
                    .count();

            Map<String, Object> item = new HashMap<>();
            item.put("period", period);
            item.put("completed", completed);
            monthlyTrend.add(item);
        }
        report.setMonthlyCompletionTrend(monthlyTrend);

        // 5. 按人员的任务完成量
        Map<String, Long> taskByUser = allTasks.stream()
                .filter(t -> "2".equals(t.getStatus()))
                .filter(t -> t.getAssignUserName() != null)
                .collect(Collectors.groupingBy(InspectTask::getAssignUserName, Collectors.counting()));
        report.setTaskCountByUser(taskByUser.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("name", e.getKey());
                    m.put("value", e.getValue());
                    return m;
                })
                .collect(Collectors.toList()));

        return report;
    }

    @Override
    public List<Map<String, Object>> getAssetHealthRanking(int top) {
        // 查询所有在用资产
        LambdaQueryWrapper<AssetInfo> assetQuery = new LambdaQueryWrapper<>();
        assetQuery.eq(AssetInfo::getAssetStatus, "1");
        List<AssetInfo> assets = assetInfoMapper.selectList(assetQuery);

        List<Map<String, Object>> ranking = new ArrayList<>();

        for (AssetInfo asset : assets) {
            // 统计该资产的异常次数
            LambdaQueryWrapper<InspectTask> taskQuery = new LambdaQueryWrapper<>();
            taskQuery.eq(InspectTask::getAssetId, asset.getAssetId());
            taskQuery.eq(InspectTask::getResult, "1"); // 异常
            long abnormalCount = taskMapper.selectCount(taskQuery);

            // 统计该资产的维修次数
            LambdaQueryWrapper<AssetRepair> repairQuery = new LambdaQueryWrapper<>();
            repairQuery.eq(AssetRepair::getAssetId, asset.getAssetId());
            long repairCount = repairMapper.selectCount(repairQuery);

            // 健康分 = 100 - 异常扣分 - 维修扣分
            // 每次异常扣5分，每次维修扣10分
            int healthScore = (int) Math.max(0, 100 - abnormalCount * 5 - repairCount * 10);

            Map<String, Object> item = new HashMap<>();
            item.put("assetId", asset.getAssetId());
            item.put("assetCode", asset.getAssetCode());
            item.put("assetName", asset.getAssetName());
            item.put("healthScore", healthScore);
            item.put("abnormalCount", abnormalCount);
            item.put("repairCount", repairCount);
            ranking.add(item);
        }

        // 按健康分排序（升序 = 最不健康的排前面）
        ranking.sort(Comparator.comparingInt(m -> (int) m.get("healthScore")));

        return ranking.stream().limit(top).collect(Collectors.toList());
    }

    // ===== 工具方法 =====

    private String getStatusName(String status) {
        if (status == null) return "未知";
        switch (status) {
            case "1": return "在用";
            case "2": return "闲置";
            case "3": return "维修中";
            case "4": return "已报废";
            default: return "未知";
        }
    }

    private <T> List<Map<String, Object>> mapToList(Map<String, T> map) {
        return map.entrySet().stream().map(e -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", e.getKey());
            item.put("value", e.getValue());
            return item;
        }).collect(Collectors.toList());
    }
}
