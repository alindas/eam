package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.InspectTask;
import com.eam.system.dto.InspectRecordDTO;
import com.eam.system.dto.InspectTaskDTO;
import com.eam.system.service.IInspectTaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 点检任务控制器
 *
 * 【任务执行流程对应的API】
 * 查看任务列表 → GET    /inspect/task/list
 * 创建临时任务 → POST   /inspect/task
 * 开始执行     → PUT    /inspect/task/start/{taskId}
 * 提交结果     → POST   /inspect/task/submit
 * 取消任务     → PUT    /inspect/task/cancel/{taskId}
 * 审核记录     → PUT    /inspect/task/review
 */
@RestController
@RequestMapping("/inspect/task")
@RequiredArgsConstructor
public class InspectTaskController {

    private final IInspectTaskService taskService;

    /** 分页查询任务列表 */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('inspect:task:list')")
    public Result<PageResult<InspectTask>> list(InspectTaskDTO dto) {
        return Result.success(taskService.selectTaskPage(dto));
    }

    /** 查询任务详情 */
    @GetMapping("/{taskId}")
    @PreAuthorize("hasAuthority('inspect:task:query')")
    public Result<InspectTask> getById(@PathVariable Long taskId) {
        return Result.success(taskService.selectTaskById(taskId));
    }

    /**
     * 创建临时点检任务
     * POST /api/inspect/task
     *
     * 临时任务不关联计划（plan_id为空），由管理员手动创建。
     * 例如：设备出现异响，安排一次专项点检。
     */
    @PostMapping
    @PreAuthorize("hasAuthority('inspect:task:add')")
    @Log(title = "创建点检任务", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@Valid @RequestBody InspectTaskDTO dto) {
        taskService.addTask(dto);
        return Result.successMsg("创建任务成功");
    }

    /**
     * 开始执行任务
     * PUT /api/inspect/task/start/{taskId}
     */
    @PutMapping("/start/{taskId}")
    @PreAuthorize("hasAuthority('inspect:task:execute')")
    @Log(title = "开始点检", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> start(@PathVariable Long taskId) {
        taskService.startTask(taskId);
        return Result.successMsg("任务已开始");
    }

    /**
     * 提交点检结果
     * POST /api/inspect/task/submit
     *
     * 前端传入taskId、每个检查项的实际值、总结和照片。
     * 系统自动判断数值型项目是否超限，生成点检记录。
     */
    @PostMapping("/submit")
    @PreAuthorize("hasAuthority('inspect:task:execute')")
    @Log(title = "提交点检结果", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> submit(@Valid @RequestBody InspectRecordDTO dto) {
        taskService.submitResult(dto);
        return Result.successMsg("点检结果提交成功");
    }

    /** 取消任务 */
    @PutMapping("/cancel/{taskId}")
    @PreAuthorize("hasAuthority('inspect:task:cancel')")
    @Log(title = "取消点检任务", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> cancel(@PathVariable Long taskId) {
        taskService.cancelTask(taskId);
        return Result.successMsg("任务已取消");
    }

    /**
     * 审核点检记录
     * PUT /api/inspect/task/review
     *
     * 前端传入：recordId、reviewStatus（1通过 2驳回）、reviewRemark
     */
    @PutMapping("/review")
    @PreAuthorize("hasAuthority('inspect:record:review')")
    @Log(title = "审核点检记录", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> review(@RequestBody InspectRecordDTO dto) {
        taskService.reviewRecord(dto);
        return Result.successMsg("审核完成");
    }
}
