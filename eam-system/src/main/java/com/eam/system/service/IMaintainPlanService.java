package com.eam.system.service;

import com.eam.common.core.PageResult;
import com.eam.system.domain.MaintainPlan;
import com.eam.system.dto.MaintainPlanDTO;

import java.util.List;

/**
 * 维保计划 Service 接口
 *
 * 【预防性维保计划的核心逻辑】
 * 1. 创建计划时，系统自动计算下次维保时间
 * 2. 查询到期计划，触发维保提醒或自动生成工单
 * 3. 执行维保后，更新上次维保时间并重新计算下次时间
 */
public interface IMaintainPlanService {

    /**
     * 分页查询维保计划
     *
     * @param dto 查询条件
     * @return 分页结果
     */
    PageResult<MaintainPlan> selectPlanPage(MaintainPlanDTO dto);

    /**
     * 根据ID查询维保计划详情
     *
     * @param planId 计划ID
     * @return 维保计划
     */
    MaintainPlan selectPlanById(Long planId);

    /**
     * 新增维保计划
     * 系统会自动计算 nextMaintainTime（下次维保时间）
     *
     * @param dto 维保计划信息
     */
    void addPlan(MaintainPlanDTO dto);

    /**
     * 修改维保计划
     *
     * @param dto 维保计划信息
     */
    void updatePlan(MaintainPlanDTO dto);

    /**
     * 删除维保计划
     *
     * @param planId 计划ID
     */
    void deletePlan(Long planId);

    /**
     * 执行维保完成
     * 更新 lastMaintainTime 为当前时间，并根据周期重新计算 nextMaintainTime
     *
     * @param planId 计划ID
     */
    void completeMaintain(Long planId);

    /**
     * 查询到期的维保计划（用于预警和自动派工）
     *
     * @return 到期的维保计划列表
     */
    List<MaintainPlan> selectDuePlans();

    /**
     * 生成维修工单
     * 根据到期的维保计划，自动创建维修记录（AssetRepair）
     *
     * @param planId 维保计划ID
     */
    void generateRepairOrder(Long planId);
}
