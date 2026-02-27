package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.system.domain.SysDept;
import com.eam.system.dto.DeptDTO;
import com.eam.system.vo.DeptVO;

import java.util.List;

/**
 * 部门管理 Service接口
 */
public interface ISysDeptService extends IService<SysDept> {

    /** 查询部门树形列表 */
    List<DeptVO> selectDeptTree();

    void addDept(DeptDTO deptDTO);

    void updateDept(DeptDTO deptDTO);

    void deleteDept(Long deptId);
}
