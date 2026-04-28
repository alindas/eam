package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.system.domain.SysEmployee;
import com.eam.system.dto.EmployeeDTO;
import com.eam.system.mapper.SysEmployeeMapper;
import com.eam.system.service.ISysEmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 员工管理 Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysEmployeeServiceImpl extends ServiceImpl<SysEmployeeMapper, SysEmployee> implements ISysEmployeeService {

    private final SysEmployeeMapper employeeMapper;

    @Override
    public PageResult<SysEmployee> selectEmployeePage(EmployeeDTO employeeDTO) {
        Page<SysEmployee> page = new Page<>(employeeDTO.getPageNum(), employeeDTO.getPageSize());

        LambdaQueryWrapper<SysEmployee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(employeeDTO.getEmpName()), SysEmployee::getEmpName, employeeDTO.getEmpName());
        queryWrapper.eq(employeeDTO.getDeptId() != null, SysEmployee::getDeptId, employeeDTO.getDeptId());
        queryWrapper.eq(StringUtils.hasText(employeeDTO.getStatus()), SysEmployee::getStatus, employeeDTO.getStatus());
        queryWrapper.orderByDesc(SysEmployee::getCreateTime);

        Page<SysEmployee> resultPage = employeeMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public PageResult<SysEmployee> selectEmployeeBySkill(EmployeeDTO employeeDTO, String skillName) {
        Page<SysEmployee> page = new Page<>(employeeDTO.getPageNum(), employeeDTO.getPageSize());
        LambdaQueryWrapper<SysEmployee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(employeeDTO.getSkillTags()), SysEmployee::getSkillTags, skillName);

        Page<SysEmployee> resultPage = employeeMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    @Override
    public void addEmployee(EmployeeDTO employeeDTO) {
        SysEmployee employee = new SysEmployee();
        BeanUtils.copyProperties(employeeDTO, employee);
        employeeMapper.insert(employee);
        log.info("新增员工成功: {}", employeeDTO.getEmpName());
    }

    @Override
    public void updateEmployee(EmployeeDTO employeeDTO) {
        SysEmployee employee = new SysEmployee();
        BeanUtils.copyProperties(employeeDTO, employee);
        employeeMapper.updateById(employee);
        log.info("修改员工成功: {}", employeeDTO.getEmpName());
    }

    @Override
    public void deleteEmployee(Long employeeId) {
        employeeMapper.deleteById(employeeId);
        log.info("删除员工成功: employeeId={}", employeeId);
    }
}
