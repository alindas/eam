package com.eam.controller;

import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.SysOperLog;
import com.eam.system.service.ISysOperLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志控制器
 *
 * 操作日志由 @Log 注解 + LogAspect 切面自动记录，
 * 本控制器只负责查询展示。
 */
@RestController
@RequestMapping("/system/operlog")
@RequiredArgsConstructor
public class SysOperLogController {

    private final ISysOperLogService operLogService;

    /** 分页查询操作日志 */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:operlog:list')")
    public Result<PageResult<SysOperLog>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String operName) {
        PageResult<SysOperLog> pageResult = operLogService.selectOperLogPage(pageNum, pageSize, title, operName);
        return Result.success(pageResult);
    }
}
