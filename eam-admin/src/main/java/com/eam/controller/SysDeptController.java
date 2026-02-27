package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.Result;
import com.eam.system.dto.DeptDTO;
import com.eam.system.service.ISysDeptService;
import com.eam.system.vo.DeptVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门管理控制器
 */
@RestController
@RequestMapping("/system/dept")
@RequiredArgsConstructor
public class SysDeptController {

    private final ISysDeptService deptService;

    /** 查询部门树 */
    @GetMapping("/tree")
    public Result<List<DeptVO>> tree() {
        List<DeptVO> deptTree = deptService.selectDeptTree();
        return Result.success(deptTree);
    }

    /** 新增部门 */
    @PostMapping
    @PreAuthorize("hasAuthority('system:dept:add')")
    @Log(title = "部门管理", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@Valid @RequestBody DeptDTO deptDTO) {
        deptService.addDept(deptDTO);
        return Result.successMsg("新增部门成功");
    }

    /** 修改部门 */
    @PutMapping
    @PreAuthorize("hasAuthority('system:dept:edit')")
    @Log(title = "部门管理", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@Valid @RequestBody DeptDTO deptDTO) {
        deptService.updateDept(deptDTO);
        return Result.successMsg("修改部门成功");
    }

    /** 删除部门 */
    @DeleteMapping("/{deptId}")
    @PreAuthorize("hasAuthority('system:dept:remove')")
    @Log(title = "部门管理", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long deptId) {
        deptService.deleteDept(deptId);
        return Result.successMsg("删除部门成功");
    }
}
