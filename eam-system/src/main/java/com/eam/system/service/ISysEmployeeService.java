package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.SysEmployee;
import com.eam.system.dto.EmployeeDTO;

/**
 * 员工管理 Service接口
 */
public interface ISysEmployeeService extends IService<SysEmployee> {

    PageResult<SysEmployee> selectEmployeePage(EmployeeDTO employeeDTO);

    PageResult<SysEmployee> selectEmployeeBySkill(EmployeeDTO employeeDTO, String skillName);

    void addEmployee(EmployeeDTO employeeDTO);

    void updateEmployee(EmployeeDTO employeeDTO);

    void deleteEmployee(Long employeeId);
}
