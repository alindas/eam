package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eam.system.domain.*;
import com.eam.system.mapper.*;
import com.eam.system.service.IAlertService;
import com.eam.system.service.ISysNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 预警服务实现类
 *
 * 【预警系统的整体架构】
 *
 *   定时任务（@Scheduled / XXL-JOB）
 *         ↓ 定期调用
 *   AlertServiceImpl.executeAllAlerts()
 *         ↓ 依次执行
 *   ┌─ checkAssetExpiry()      → 扫描资产表
 *   ├─ checkInspectOverdue()   → 扫描点检任务表
 *   ├─ checkRepairTimeout()    → 扫描维修记录表
 *   ├─ checkLowStock()         → 扫描备件表
 *   └─ checkMaintainDue()      → 扫描维保计划表
 *         ↓ 发现异常
 *   ISysNotificationService.sendNotification()
 *         ↓ 写入
 *   sys_notification 表 → 前端展示
 *
 * 【关于接收者的确定】
 * 在实际系统中，不同类型的预警应该通知不同的人员：
 * - 资产到期 → 资产管理员
 * - 点检超期 → 点检负责人
 * - 维修超时 → 维修主管
 * - 库存不足 → 仓库管理员
 * - 维保提醒 → 维保责任人
 *
 * 本项目为简化处理，统一通知管理员（userId=1）。
 * 生产环境中应根据角色/职责动态确定接收者。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements IAlertService {

    private final AssetInfoMapper assetInfoMapper;
    private final InspectTaskMapper inspectTaskMapper;
    private final AssetRepairMapper assetRepairMapper;
    private final BaseSparePartMapper sparePartMapper;
    private final MaintainPlanMapper maintainPlanMapper;
    private final ISysNotificationService notificationService;

    /** 默认通知接收者（管理员用户ID），生产环境应动态获取 */
    private static final Long DEFAULT_RECEIVER = 1L;

    /**
     * 检查资产到期预警
     *
     * 检查内容：
     * 1. 质保到期：warrantyEnd 在未来30天内
     * 2. 折旧完成：currentValue = 0 且状态仍为在用
     */
    @Override
    public void checkAssetExpiry() {
        log.info("====== 开始检查资产到期预警 ======");

        // 查询所有在用资产
        LambdaQueryWrapper<AssetInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AssetInfo::getAssetStatus, "1"); // 在用状态
        List<AssetInfo> assets = assetInfoMapper.selectList(queryWrapper);

        LocalDate today = LocalDate.now();
        LocalDate thirtyDaysLater = today.plusDays(30);

        for (AssetInfo asset : assets) {
            // 检查质保到期
            if (asset.getWarrantyEndDate() != null) {
                if (asset.getWarrantyEndDate().isBefore(today)) {
                    // 质保已过期
                    notificationService.sendNotification(
                            "资产质保已过期",
                            String.format("资产[%s - %s]质保已于%s过期，请注意维保风险。",
                                    asset.getAssetCode(), asset.getAssetName(), asset.getWarrantyEndDate()),
                            "1", "1", "asset", asset.getAssetId(), DEFAULT_RECEIVER
                    );
                } else if (asset.getWarrantyEndDate().isBefore(thirtyDaysLater)) {
                    // 质保即将到期（30天内）
                    long daysLeft = ChronoUnit.DAYS.between(today, asset.getWarrantyEndDate());
                    notificationService.sendNotification(
                            "资产质保即将到期",
                            String.format("资产[%s - %s]质保将于%s到期，剩余%d天。",
                                    asset.getAssetCode(), asset.getAssetName(), asset.getWarrantyEndDate(), daysLeft),
                            "1", "2", "asset", asset.getAssetId(), DEFAULT_RECEIVER
                    );
                }
            }

            // 检查折旧完成
            if (asset.getCurrentValue() != null
                    && asset.getCurrentValue().compareTo(BigDecimal.ZERO) <= 0) {
                notificationService.sendNotification(
                        "资产折旧已完成",
                        String.format("资产[%s - %s]净值已降为0，折旧已完成，请评估是否报废。",
                                asset.getAssetCode(), asset.getAssetName()),
                        "1", "3", "asset", asset.getAssetId(), DEFAULT_RECEIVER
                );
            }
        }

        log.info("====== 资产到期预警检查完成，扫描{}台资产 ======", assets.size());
    }

    /**
     * 检查点检超期预警
     *
     * 逻辑：查找状态为"待执行"或"执行中"且计划结束时间已过的点检任务
     */
    @Override
    public void checkInspectOverdue() {
        log.info("====== 开始检查点检超期预警 ======");

        LambdaQueryWrapper<InspectTask> queryWrapper = new LambdaQueryWrapper<>();
        // 只查待执行(0)和执行中(1)的任务
        queryWrapper.in(InspectTask::getStatus, "0", "1");
        // 计划结束时间已过
        queryWrapper.lt(InspectTask::getPlanEndTime, LocalDateTime.now());
        List<InspectTask> overdueTasks = inspectTaskMapper.selectList(queryWrapper);

        for (InspectTask task : overdueTasks) {
            long overdueHours = ChronoUnit.HOURS.between(task.getPlanEndTime(), LocalDateTime.now());
            notificationService.sendNotification(
                    "点检任务超期未完成",
                    String.format("点检任务[%s]已超期%d小时未完成，请尽快处理。",
                            task.getTaskCode(), overdueHours),
                    "2", "1", "inspect", task.getTaskId(), DEFAULT_RECEIVER
            );
        }

        log.info("====== 点检超期预警检查完成，发现{}个超期任务 ======", overdueTasks.size());
    }

    /**
     * 检查维修超时预警
     *
     * 逻辑：查找状态为"待维修"或"维修中"且超过48小时的维修记录
     */
    @Override
    public void checkRepairTimeout() {
        log.info("====== 开始检查维修超时预警 ======");

        // 48小时前的时间点
        LocalDateTime timeoutThreshold = LocalDateTime.now().minusHours(48);

        LambdaQueryWrapper<AssetRepair> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(AssetRepair::getStatus, "0", "1"); // 待维修或维修中
        queryWrapper.lt(AssetRepair::getFaultTime, timeoutThreshold); // 报修时间 > 48小时
        List<AssetRepair> timeoutRepairs = assetRepairMapper.selectList(queryWrapper);

        for (AssetRepair repair : timeoutRepairs) {
            long hours = ChronoUnit.HOURS.between(repair.getFaultTime(), LocalDateTime.now());
            notificationService.sendNotification(
                    "维修工单超时预警",
                    String.format("维修工单[%s]（资产：%s）已超过%d小时未完成，请关注处理进度。",
                            repair.getRepairCode(), repair.getAssetName(), hours),
                    "3", "1", "repair", repair.getRepairId(), DEFAULT_RECEIVER
            );
        }

        log.info("====== 维修超时预警检查完成，发现{}个超时工单 ======", timeoutRepairs.size());
    }

    /**
     * 检查备件库存不足预警
     *
     * 逻辑：查询库存数量 < 最低库存的备件
     */
    @Override
    public void checkLowStock() {
        log.info("====== 开始检查库存不足预警 ======");

        List<BaseSparePart> lowStockParts = sparePartMapper.selectLowStockParts();

        for (BaseSparePart part : lowStockParts) {
            int shortage = part.getMinStock() - part.getStockQuantity();
            notificationService.sendNotification(
                    "备件库存不足预警",
                    String.format("备件[%s - %s]当前库存%d，低于安全库存%d，缺口%d，请及时补货。",
                            part.getPartCode(), part.getPartName(),
                            part.getStockQuantity(), part.getMinStock(), shortage),
                    "4", "2", "spare_part", part.getPartId(), DEFAULT_RECEIVER
            );
        }

        log.info("====== 库存不足预警检查完成，发现{}种备件库存不足 ======", lowStockParts.size());
    }

    /**
     * 检查维保到期提醒
     *
     * 逻辑：查询 nextMaintainTime <= 当前时间 的启用计划
     */
    @Override
    public void checkMaintainDue() {
        log.info("====== 开始检查维保到期提醒 ======");

        List<MaintainPlan> duePlans = maintainPlanMapper.selectDuePlans();

        for (MaintainPlan plan : duePlans) {
            // 计算超期天数
            long overdueDays = ChronoUnit.DAYS.between(plan.getNextMaintainTime(), LocalDateTime.now());
            String urgency = overdueDays > 7 ? "1" : "2"; // 超过7天为紧急

            notificationService.sendNotification(
                    "维保计划到期提醒",
                    String.format("维保计划[%s - %s]（资产：%s）已到期%d天，请尽快安排维保。",
                            plan.getPlanCode(), plan.getPlanName(), plan.getAssetName(), overdueDays),
                    "5", urgency, "maintain", plan.getPlanId(),
                    plan.getResponsibleId() != null ? plan.getResponsibleId() : DEFAULT_RECEIVER
            );
        }

        log.info("====== 维保到期提醒检查完成，发现{}个到期计划 ======", duePlans.size());
    }

    /**
     * 执行所有预警检查
     *
     * 【使用方式】
     * 方式一：配合 @Scheduled 注解定时执行
     *   @Scheduled(cron = "0 0 8 * * ?") → 每天早上8点执行
     *
     * 方式二：配合 XXL-JOB 调度平台
     *   创建 JobHandler，在 execute 方法中调用此方法
     *
     * 方式三：手动触发（通过 Controller 接口）
     *   管理员可以在界面上手动点击"执行预警检查"
     */
    @Override
    public void executeAllAlerts() {
        log.info("========== 开始执行全部预警检查 ==========");
        long startTime = System.currentTimeMillis();

        try {
            checkAssetExpiry();
            checkInspectOverdue();
            checkRepairTimeout();
            checkLowStock();
            checkMaintainDue();
        } catch (Exception e) {
            log.error("预警检查过程中发生异常", e);
        }

        long elapsed = System.currentTimeMillis() - startTime;
        log.info("========== 全部预警检查完成，耗时{}ms ==========", elapsed);
    }
}
