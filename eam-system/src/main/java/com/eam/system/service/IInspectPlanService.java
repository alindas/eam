package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.InspectPlan;
import com.eam.system.dto.InspectPlanDTO;

/**
 * 点检计划 Service接口
 */
public interface IInspectPlanService extends IService<InspectPlan> {

    /** 分页查询计划列表 */
    PageResult<InspectPlan> selectPlanPage(InspectPlanDTO dto);

    /** 根据ID查询计划 */
    InspectPlan selectPlanById(Long planId);

    /** 新增计划 */
    void addPlan(InspectPlanDTO dto);

    /** 修改计划 */
    void updatePlan(InspectPlanDTO dto);

    /** 删除计划 */
    void deletePlan(Long planId);

    /**
     * 根据计划生成点检任务（核心方法）
     * 通常由定时任务每日调用，检查哪些计划需要生成当天的任务
     */
    void generateTasks();
}
