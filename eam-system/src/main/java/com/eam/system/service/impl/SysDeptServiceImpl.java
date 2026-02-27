package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.SysDept;
import com.eam.system.dto.DeptDTO;
import com.eam.system.mapper.SysDeptMapper;
import com.eam.system.service.ISysDeptService;
import com.eam.system.vo.DeptVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门管理 Service实现类
 * 部门也是树形结构，逻辑类似菜单
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements ISysDeptService {

    private final SysDeptMapper deptMapper;

    @Override
    public List<DeptVO> selectDeptTree() {
        LambdaQueryWrapper<SysDept> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDept::getStatus, "0");
        queryWrapper.orderByAsc(SysDept::getParentId, SysDept::getOrderNum);
        List<SysDept> deptList = deptMapper.selectList(queryWrapper);

        List<DeptVO> deptVOList = deptList.stream().map(dept -> {
            DeptVO vo = new DeptVO();
            BeanUtils.copyProperties(dept, vo);
            return vo;
        }).collect(Collectors.toList());

        return buildDeptTree(deptVOList);
    }

    @Override
    public void addDept(DeptDTO deptDTO) {
        SysDept dept = new SysDept();
        BeanUtils.copyProperties(deptDTO, dept);
        deptMapper.insert(dept);
        log.info("新增部门成功: {}", deptDTO.getDeptName());
    }

    @Override
    public void updateDept(DeptDTO deptDTO) {
        if (deptDTO.getDeptId().equals(deptDTO.getParentId())) {
            throw new BusinessException("修改失败，上级部门不能是自己");
        }
        SysDept dept = new SysDept();
        BeanUtils.copyProperties(deptDTO, dept);
        deptMapper.updateById(dept);
        log.info("修改部门成功: {}", deptDTO.getDeptName());
    }

    @Override
    public void deleteDept(Long deptId) {
        // 检查是否有子部门
        LambdaQueryWrapper<SysDept> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDept::getParentId, deptId);
        if (deptMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException("存在子部门，不允许删除");
        }
        deptMapper.deleteById(deptId);
        log.info("删除部门成功: deptId={}", deptId);
    }

    /** 构建部门树 */
    private List<DeptVO> buildDeptTree(List<DeptVO> allDepts) {
        List<DeptVO> roots = new ArrayList<>();
        for (DeptVO dept : allDepts) {
            if (dept.getParentId() == null || dept.getParentId() == 0L) {
                dept.setChildren(getChildren(dept.getDeptId(), allDepts));
                roots.add(dept);
            }
        }
        return roots;
    }

    private List<DeptVO> getChildren(Long parentId, List<DeptVO> allDepts) {
        List<DeptVO> children = new ArrayList<>();
        for (DeptVO dept : allDepts) {
            if (parentId.equals(dept.getParentId())) {
                dept.setChildren(getChildren(dept.getDeptId(), allDepts));
                children.add(dept);
            }
        }
        return children;
    }
}
