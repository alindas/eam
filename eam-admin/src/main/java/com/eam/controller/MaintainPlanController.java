package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.MaintainPlan;
import com.eam.system.dto.MaintainPlanDTO;
import com.eam.system.service.IMaintainPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 维保计划控制器
 *
 * 【维保计划的操作接口】
 * 1. 标准 CRUD
 * 2. /complete/{planId}  → 标记维保完成（重新计算下次维保时间）
 * 3. /generate/{planId}  → 根据维保计划生成维修工单
 * 4. /due                → 查询到期的维保计划
 *
 * 【API路径】
 * /api/maintain/plan/xxx
 */
@RestController
@RequestMapping("/maintain/plan")
@RequiredArgsConstructor
public class MaintainPlanController {

    private final IMaintainPlanService maintainPlanService;

    /**
     * 分页查询维保计划
     * GET /api/maintain/plan/list
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('maintain:plan:list')")
    public Result<PageResult<MaintainPlan>> list(MaintainPlanDTO dto) {
        PageResult<MaintainPlan> pageResult = maintainPlanService.selectPlanPage(dto);
        return Result.success(pageResult);
    }

    /**
     * 查询维保计划详情
     * GET /api/maintain/plan/{planId}
     */
    @GetMapping("/{planId}")
    @PreAuthorize("hasAuthority('maintain:plan:query')")
    public Result<MaintainPlan> getById(@PathVariable Long planId) {
        MaintainPlan plan = maintainPlanService.selectPlanById(planId);
        return Result.success(plan);
    }

    /**
     * 新增维保计划
     * POST /api/maintain/plan
     */
    @PostMapping
    @PreAuthorize("hasAuthority('maintain:plan:add')")
    @Log(title = "维保计划", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@RequestBody MaintainPlanDTO dto) {
        maintainPlanService.addPlan(dto);
        return Result.successMsg("新增维保计划成功");
    }

    /**
     * 修改维保计划
     * PUT /api/maintain/plan
     */
    @PutMapping
    @PreAuthorize("hasAuthority('maintain:plan:edit')")
    @Log(title = "维保计划", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@RequestBody MaintainPlanDTO dto) {
        maintainPlanService.updatePlan(dto);
        return Result.successMsg("修改维保计划成功");
    }

    /**
     * 删除维保计划
     * DELETE /api/maintain/plan/{planId}
     */
    @DeleteMapping("/{planId}")
    @PreAuthorize("hasAuthority('maintain:plan:remove')")
    @Log(title = "维保计划", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long planId) {
        maintainPlanService.deletePlan(planId);
        return Result.successMsg("删除维保计划成功");
    }

    /**
     * 标记维保完成
     * POST /api/maintain/plan/complete/{planId}
     *
     * 【操作效果】
     * 1. 更新 lastMaintainTime 为当前时间
     * 2. 自动计算 nextMaintainTime（当前时间 + 周期）
     */
    @PostMapping("/complete/{planId}")
    @PreAuthorize("hasAuthority('maintain:plan:edit')")
    @Log(title = "维保完成", businessType = Constants.BUSINESS_TYPE_OTHER)
    public Result<Void> complete(@PathVariable Long planId) {
        maintainPlanService.completeMaintain(planId);
        return Result.successMsg("维保完成，已自动计算下次维保时间");
    }

    /**
     * 根据维保计划生成维修工单
     * POST /api/maintain/plan/generate/{planId}
     *
     * 【操作效果】
     * 系统会自动创建一条 AssetRepair 维修记录，
     * 维修人员可以在维修工单列表中看到这条自动生成的工单。
     */
    @PostMapping("/generate/{planId}")
    @PreAuthorize("hasAuthority('maintain:plan:generate')")
    @Log(title = "生成维修工单", businessType = Constants.BUSINESS_TYPE_OTHER)
    public Result<Void> generate(@PathVariable Long planId) {
        maintainPlanService.generateRepairOrder(planId);
        return Result.successMsg("已根据维保计划生成维修工单");
    }

    /**
     * 查询到期的维保计划
     * GET /api/maintain/plan/due
     *
     * 管理人员可以查看哪些维保计划已经到期需要执行。
     */
    @GetMapping("/due")
    @PreAuthorize("hasAuthority('maintain:plan:list')")
    public Result<List<MaintainPlan>> duePlans() {
        List<MaintainPlan> duePlans = maintainPlanService.selectDuePlans();
        return Result.success(duePlans);
    }
}
