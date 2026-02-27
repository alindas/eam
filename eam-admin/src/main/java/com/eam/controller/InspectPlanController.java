package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.InspectPlan;
import com.eam.system.dto.InspectPlanDTO;
import com.eam.system.service.IInspectPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 点检计划控制器
 *
 * 【关键接口：手动触发任务生成】
 * POST /inspect/plan/generate
 * 通常由定时任务自动调用，也可由管理员手动触发。
 */
@RestController
@RequestMapping("/inspect/plan")
@RequiredArgsConstructor
public class InspectPlanController {

    private final IInspectPlanService planService;

    /** 分页查询计划列表 */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('inspect:plan:list')")
    public Result<PageResult<InspectPlan>> list(InspectPlanDTO dto) {
        return Result.success(planService.selectPlanPage(dto));
    }

    /** 查询计划详情 */
    @GetMapping("/{planId}")
    @PreAuthorize("hasAuthority('inspect:plan:query')")
    public Result<InspectPlan> getById(@PathVariable Long planId) {
        return Result.success(planService.selectPlanById(planId));
    }

    /** 新增计划 */
    @PostMapping
    @PreAuthorize("hasAuthority('inspect:plan:add')")
    @Log(title = "点检计划", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@Valid @RequestBody InspectPlanDTO dto) {
        planService.addPlan(dto);
        return Result.successMsg("新增点检计划成功");
    }

    /** 修改计划 */
    @PutMapping
    @PreAuthorize("hasAuthority('inspect:plan:edit')")
    @Log(title = "点检计划", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@Valid @RequestBody InspectPlanDTO dto) {
        planService.updatePlan(dto);
        return Result.successMsg("修改成功");
    }

    /** 删除计划 */
    @DeleteMapping("/{planId}")
    @PreAuthorize("hasAuthority('inspect:plan:remove')")
    @Log(title = "点检计划", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long planId) {
        planService.deletePlan(planId);
        return Result.successMsg("删除成功");
    }

    /**
     * 手动触发任务生成
     * POST /api/inspect/plan/generate
     *
     * 扫描所有启用的计划，生成今日的点检任务。
     * 生产环境中这个方法通常由定时任务（如XXL-JOB）调用，
     * 这里提供HTTP接口方便管理员手动触发。
     */
    @PostMapping("/generate")
    @PreAuthorize("hasAuthority('inspect:plan:add')")
    @Log(title = "生成点检任务", businessType = Constants.BUSINESS_TYPE_OTHER)
    public Result<Void> generateTasks() {
        planService.generateTasks();
        return Result.successMsg("点检任务生成完成");
    }
}
