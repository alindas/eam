package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.AssetInfo;
import com.eam.system.domain.AssetRepair;
import com.eam.system.domain.MaintainPlan;
import com.eam.system.dto.MaintainPlanDTO;
import com.eam.system.mapper.AssetInfoMapper;
import com.eam.system.mapper.AssetRepairMapper;
import com.eam.system.mapper.MaintainPlanMapper;
import com.eam.system.service.IMaintainPlanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 维保计划 Service 实现类
 *
 * 【维保计划的核心逻辑】
 * 本服务最重要的功能是"周期计算"和"工单生成"：
 *
 * 1. 创建计划时 → 自动计算 nextMaintainTime
 * 2. 执行维保后 → 更新 lastMaintainTime，重新计算 nextMaintainTime
 * 3. 到期后     → 可生成维修工单（AssetRepair）
 *
 * 【周期计算示例】
 * 如果 cycleType=month, cycleValue=3, lastMaintainTime=2024-01-15：
 * 则 nextMaintainTime = 2024-01-15 + 3个月 = 2024-04-15
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaintainPlanServiceImpl extends ServiceImpl<MaintainPlanMapper, MaintainPlan>
        implements IMaintainPlanService {

    private final MaintainPlanMapper maintainPlanMapper;
    private final AssetInfoMapper assetInfoMapper;
    private final AssetRepairMapper assetRepairMapper;

    @Override
    public PageResult<MaintainPlan> selectPlanPage(MaintainPlanDTO dto) {
        Page<MaintainPlan> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<MaintainPlan> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(dto.getPlanName()), MaintainPlan::getPlanName, dto.getPlanName());
        queryWrapper.eq(StringUtils.hasText(dto.getMaintainType()), MaintainPlan::getMaintainType, dto.getMaintainType());
        queryWrapper.eq(StringUtils.hasText(dto.getStatus()), MaintainPlan::getStatus, dto.getStatus());
        if (dto.getAssetId() != null) {
            queryWrapper.eq(MaintainPlan::getAssetId, dto.getAssetId());
        }
        queryWrapper.orderByAsc(MaintainPlan::getNextMaintainTime);

        Page<MaintainPlan> resultPage = maintainPlanMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public MaintainPlan selectPlanById(Long planId) {
        return maintainPlanMapper.selectById(planId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPlan(MaintainPlanDTO dto) {
        // 验证资产是否存在
        AssetInfo asset = assetInfoMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("关联的资产不存在");
        }

        MaintainPlan plan = new MaintainPlan();
        BeanUtils.copyProperties(dto, plan);

        // 自动生成计划编号
        String planCode = "MP-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + asset.getAssetId();
        plan.setPlanCode(planCode);

        // 填充资产冗余信息
        plan.setAssetCode(asset.getAssetCode());
        plan.setAssetName(asset.getAssetName());

        // 计算下次维保时间
        LocalDateTime now = LocalDateTime.now();
        plan.setNextMaintainTime(calculateNextTime(now, plan.getCycleType(), plan.getCycleValue()));

        maintainPlanMapper.insert(plan);
        log.info("新增维保计划：{} 下次维保时间：{}", plan.getPlanName(), plan.getNextMaintainTime());
    }

    @Override
    public void updatePlan(MaintainPlanDTO dto) {
        MaintainPlan existing = maintainPlanMapper.selectById(dto.getPlanId());
        if (existing == null) {
            throw new BusinessException("维保计划不存在");
        }

        BeanUtils.copyProperties(dto, existing);

        // 如果修改了周期，重新计算下次维保时间
        if (dto.getCycleType() != null || dto.getCycleValue() != null) {
            LocalDateTime baseTime = existing.getLastMaintainTime() != null
                    ? existing.getLastMaintainTime() : LocalDateTime.now();
            existing.setNextMaintainTime(calculateNextTime(baseTime, existing.getCycleType(), existing.getCycleValue()));
        }

        maintainPlanMapper.updateById(existing);
        log.info("修改维保计划：{}", existing.getPlanName());
    }

    @Override
    public void deletePlan(Long planId) {
        maintainPlanMapper.deleteById(planId);
    }

    /**
     * 执行维保完成
     *
     * 【业务流程】
     * 1. 更新 lastMaintainTime 为当前时间
     * 2. 根据周期重新计算 nextMaintainTime
     * 3. 保存更新
     *
     * 这样每次维保完成后，系统自动安排下一次维保时间。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeMaintain(Long planId) {
        MaintainPlan plan = maintainPlanMapper.selectById(planId);
        if (plan == null) {
            throw new BusinessException("维保计划不存在");
        }

        // 更新上次维保时间
        LocalDateTime now = LocalDateTime.now();
        plan.setLastMaintainTime(now);

        // 重新计算下次维保时间
        plan.setNextMaintainTime(calculateNextTime(now, plan.getCycleType(), plan.getCycleValue()));

        maintainPlanMapper.updateById(plan);
        log.info("维保完成：{} 下次维保时间：{}", plan.getPlanName(), plan.getNextMaintainTime());
    }

    @Override
    public List<MaintainPlan> selectDuePlans() {
        return maintainPlanMapper.selectDuePlans();
    }

    /**
     * 根据到期的维保计划，自动生成维修工单
     *
     * 【自动派工的实现】
     * 将维保计划转换为维修记录（AssetRepair），这样维修人员
     * 可以在维修工单列表中看到待执行的维保任务。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateRepairOrder(Long planId) {
        MaintainPlan plan = maintainPlanMapper.selectById(planId);
        if (plan == null) {
            throw new BusinessException("维保计划不存在");
        }

        // 创建维修工单
        AssetRepair repair = new AssetRepair();
        String repairCode = "WB-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + plan.getAssetId();
        repair.setRepairCode(repairCode);
        repair.setAssetId(plan.getAssetId());
        repair.setAssetCode(plan.getAssetCode());
        repair.setAssetName(plan.getAssetName());
        repair.setFaultDescription("【预防性维保】" + plan.getPlanName() + " - " + plan.getMaintainContent());
        repair.setFaultTime(LocalDateTime.now());
        repair.setFaultLevel("3"); // 一般（预防性维保不是紧急故障）
        repair.setStatus("0"); // 待维修

        // 如果有指定责任人，自动指派
        if (plan.getResponsibleId() != null) {
            repair.setRepairUserId(plan.getResponsibleId());
            repair.setRepairUserName(plan.getResponsibleName());
        }

        assetRepairMapper.insert(repair);
        log.info("维保计划[{}]已自动生成维修工单：{}", plan.getPlanCode(), repairCode);
    }

    /**
     * 根据周期类型和周期值，计算下次维保时间
     *
     * 【LocalDateTime 的日期运算】
     * Java 8 的 LocalDateTime 提供了丰富的日期运算方法：
     * - plusDays(n)     加 n 天
     * - plusWeeks(n)    加 n 周
     * - plusMonths(n)   加 n 个月
     * - plusYears(n)    加 n 年
     *
     * 【switch 表达式（Java 14+）】
     * 本方法使用了 Java 14 引入的 switch 表达式语法，
     * 用 -> 代替传统的 case/break，更简洁。
     *
     * @param baseTime  基准时间（上次维保时间或当前时间）
     * @param cycleType 周期类型
     * @param cycleValue 周期值
     * @return 下次维保时间
     */
    private LocalDateTime calculateNextTime(LocalDateTime baseTime, String cycleType, Integer cycleValue) {
        if (cycleType == null || cycleValue == null || cycleValue <= 0) {
            // 如果周期配置不完整，默认1个月后
            return baseTime.plusMonths(1);
        }

        return switch (cycleType) {
            case "day" -> baseTime.plusDays(cycleValue);
            case "week" -> baseTime.plusWeeks(cycleValue);
            case "month" -> baseTime.plusMonths(cycleValue);
            case "quarter" -> baseTime.plusMonths((long) cycleValue * 3);
            case "year" -> baseTime.plusYears(cycleValue);
            default -> baseTime.plusMonths(1); // 未知类型默认1个月
        };
    }
}
