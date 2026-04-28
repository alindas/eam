package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.SysEmployee;
import com.eam.system.dto.EmployeeDTO;
import com.eam.system.service.ISysEmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 员工管理控制器
 */
@RestController
@RequestMapping("/system/employee")
@RequiredArgsConstructor
public class SysEmployeeController {

    private final ISysEmployeeService employeeService;

    /** 分页查询员工列表 */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:employee:list')")
    public Result<PageResult<SysEmployee>> list(EmployeeDTO employeeDTO) {
        PageResult<SysEmployee> pageResult = employeeService.selectEmployeePage(employeeDTO);
        return Result.success(pageResult);
    }

    @GetMapping("/skill")
    public Result<PageResult<SysEmployee>> skill(@RequestBody EmployeeDTO employeeDTO, @RequestParam String skill) {
        PageResult<SysEmployee> pageResult = employeeService.selectEmployeeBySkill(employeeDTO, skill);
        return Result.success(pageResult);
    }

    /** 查询员工详情 */
    @GetMapping("/{employeeId}")
    @PreAuthorize("hasAuthority('system:employee:query')")
    public Result<SysEmployee> getById(@PathVariable Long employeeId) {
        SysEmployee employee = employeeService.getById(employeeId);
        return Result.success(employee);
    }

    /** 新增员工 */
    @PostMapping
    @PreAuthorize("hasAuthority('system:employee:add')")
    @Log(title = "员工管理", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@Valid @RequestBody EmployeeDTO employeeDTO) {
        employeeService.addEmployee(employeeDTO);
        return Result.successMsg("新增员工成功");
    }

    /** 修改员工 */
    @PutMapping
    @PreAuthorize("hasAuthority('system:employee:edit')")
    @Log(title = "员工管理", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@Valid @RequestBody EmployeeDTO employeeDTO) {
        employeeService.updateEmployee(employeeDTO);
        return Result.successMsg("修改员工成功");
    }

    /** 删除员工 */
    @DeleteMapping("/{employeeId}")
    @PreAuthorize("hasAuthority('system:employee:remove')")
    @Log(title = "员工管理", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long employeeId) {
        employeeService.deleteEmployee(employeeId);
        return Result.successMsg("删除员工成功");
    }
}
