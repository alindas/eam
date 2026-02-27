package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.*;
import com.eam.system.dto.InspectPlanDTO;
import com.eam.system.mapper.*;
import com.eam.system.service.IInspectPlanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 点检计划 Service实现类
 *
 * 【核心功能：自动生成任务】
 * generateTasks() 方法是本系统的核心方法之一。
 * 它检查所有启用的计划，判断今天是否需要生成任务，
 * 如果需要就自动创建点检任务并分配给执行人。
 *
 * 这个方法通常由定时任务（如 @Scheduled 或 XXL-JOB）每日凌晨调用。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InspectPlanServiceImpl extends ServiceImpl<InspectPlanMapper, InspectPlan>
        implements IInspectPlanService {

    private final InspectPlanMapper planMapper;
    private final InspectTaskMapper taskMapper;
    private final InspectStandardMapper standardMapper;
    private final AssetInfoMapper assetInfoMapper;
    private final SysEmployeeMapper employeeMapper;

    @Override
    public PageResult<InspectPlan> selectPlanPage(InspectPlanDTO dto) {
        Page<InspectPlan> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<InspectPlan> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(dto.getPlanName()),
                InspectPlan::getPlanName, dto.getPlanName());
        queryWrapper.eq(StringUtils.hasText(dto.getCycleType()),
                InspectPlan::getCycleType, dto.getCycleType());
        queryWrapper.eq(StringUtils.hasText(dto.getStatus()),
                InspectPlan::getStatus, dto.getStatus());
        queryWrapper.orderByDesc(InspectPlan::getCreateTime);

        Page<InspectPlan> resultPage = planMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public InspectPlan selectPlanById(Long planId) {
        InspectPlan plan = planMapper.selectById(planId);
        if (plan == null) {
            throw new BusinessException("点检计划不存在");
        }
        return plan;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPlan(InspectPlanDTO dto) {
        // 验证标准是否存在
        if (standardMapper.selectById(dto.getStandardId()) == null) {
            throw new BusinessException("关联的点检标准不存在");
        }

        InspectPlan plan = new InspectPlan();
        BeanUtils.copyProperties(dto, plan);

        // 生成计划编码
        String planCode = "PL-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        plan.setPlanCode(planCode);

        // 计算下次执行时间
        plan.setNextExecuteTime(calculateNextExecuteTime(plan));

        planMapper.insert(plan);
        log.info("新增点检计划：{}", planCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePlan(InspectPlanDTO dto) {
        InspectPlan existing = planMapper.selectById(dto.getPlanId());
        if (existing == null) {
            throw new BusinessException("点检计划不存在");
        }
        InspectPlan plan = new InspectPlan();
        BeanUtils.copyProperties(dto, plan);
        planMapper.updateById(plan);
        log.info("修改点检计划：{}", dto.getPlanId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePlan(Long planId) {
        planMapper.deleteById(planId);
        log.info("删除点检计划：{}", planId);
    }

    /**
     * 根据所有启用的计划自动生成今日的点检任务
     *
     * 【执行逻辑】
     * 1. 查询所有状态正常、在有效期内的计划
     * 2. 判断今天是否是该计划的执行日
     * 3. 如果是，生成点检任务
     * 4. 更新计划的上次/下次执行时间
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateTasks() {
        log.info("开始自动生成点检任务...");
        LocalDate today = LocalDate.now();

        // 查询所有启用且在有效期内的计划
        LambdaQueryWrapper<InspectPlan> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(InspectPlan::getStatus, "0"); // 启用状态
        queryWrapper.le(InspectPlan::getStartDate, today); // 已开始
        queryWrapper.and(q -> q.isNull(InspectPlan::getEndDate) // 无结束日期
                .or().ge(InspectPlan::getEndDate, today));      // 或未结束
        List<InspectPlan> plans = planMapper.selectList(queryWrapper);

        int generatedCount = 0;
        for (InspectPlan plan : plans) {
            if (shouldGenerateToday(plan, today)) {
                try {
                    createTaskFromPlan(plan);
                    // 更新执行时间
                    plan.setLastExecuteTime(LocalDateTime.now());
                    plan.setNextExecuteTime(calculateNextExecuteTime(plan));
                    planMapper.updateById(plan);
                    generatedCount++;
                } catch (Exception e) {
                    log.error("计划{}生成任务失败：{}", plan.getPlanCode(), e.getMessage());
                }
            }
        }
        log.info("点检任务生成完成，共生成 {} 个任务", generatedCount);
    }

    /**
     * 判断今天是否应该生成任务
     */
    private boolean shouldGenerateToday(InspectPlan plan, LocalDate today) {
        // 如果下次执行时间为空或已过期，需要生成
        if (plan.getNextExecuteTime() == null) {
            return true;
        }
        return !plan.getNextExecuteTime().toLocalDate().isAfter(today);
    }

    /**
     * 根据计划创建点检任务
     */
    private void createTaskFromPlan(InspectPlan plan) {
        AssetInfo asset = assetInfoMapper.selectById(plan.getAssetId());

        InspectTask task = new InspectTask();
        String taskCode = "DJ-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + plan.getPlanId();
        task.setTaskCode(taskCode);
        task.setTaskName(plan.getPlanName() + " - " + LocalDate.now().toString());
        task.setPlanId(plan.getPlanId());
        task.setStandardId(plan.getStandardId());
        task.setAssetId(plan.getAssetId());
        if (asset != null) {
            task.setAssetCode(asset.getAssetCode());
            task.setAssetName(asset.getAssetName());
        }
        task.setAssignUserId(plan.getAssignUserId());
        if (plan.getAssignUserId() != null) {
            SysEmployee emp = employeeMapper.selectById(plan.getAssignUserId());
            if (emp != null) {
                task.setAssignUserName(emp.getEmpName());
            }
        }

        // 计划时间：今天的执行时间到今天结束
        LocalDateTime planStart = LocalDate.now().atStartOfDay();
        LocalDateTime planEnd = LocalDate.now().atTime(23, 59, 59);
        task.setPlanStartTime(planStart);
        task.setPlanEndTime(planEnd);
        task.setStatus("0"); // 待执行
        task.setTaskType("0"); // 计划任务

        taskMapper.insert(task);
        log.debug("生成点检任务：{}", taskCode);
    }

    /**
     * 计算下次执行时间
     */
    private LocalDateTime calculateNextExecuteTime(InspectPlan plan) {
        LocalDate today = LocalDate.now();
        int cycleValue = plan.getCycleValue() != null ? plan.getCycleValue() : 1;

        LocalDate nextDate;
        switch (plan.getCycleType()) {
            case "daily":
                nextDate = today.plusDays(cycleValue);
                break;
            case "weekly":
                nextDate = today.plusWeeks(cycleValue);
                break;
            case "monthly":
                nextDate = today.plusMonths(cycleValue);
                break;
            case "quarterly":
                nextDate = today.plusMonths((long) cycleValue * 3);
                break;
            case "yearly":
                nextDate = today.plusYears(cycleValue);
                break;
            default:
                nextDate = today.plusDays(1);
        }
        return nextDate.atStartOfDay();
    }
}
