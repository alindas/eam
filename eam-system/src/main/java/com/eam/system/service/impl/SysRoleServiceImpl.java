package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.SysRole;
import com.eam.system.domain.SysRoleMenu;
import com.eam.system.dto.RoleDTO;
import com.eam.system.mapper.SysRoleMapper;
import com.eam.system.mapper.SysRoleMenuMapper;
import com.eam.system.service.ISysRoleService;
import com.eam.system.vo.RoleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 角色管理 Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements ISysRoleService {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;

    @Override
    public PageResult<RoleVO> selectRolePage(RoleDTO roleDTO) {
        Page<SysRole> page = new Page<>(roleDTO.getPageNum(), roleDTO.getPageSize());

        LambdaQueryWrapper<SysRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(roleDTO.getRoleName()), SysRole::getRoleName, roleDTO.getRoleName());
        queryWrapper.eq(StringUtils.hasText(roleDTO.getStatus()), SysRole::getStatus, roleDTO.getStatus());
        queryWrapper.orderByAsc(SysRole::getOrderNum);

        Page<SysRole> resultPage = roleMapper.selectPage(page, queryWrapper);

        List<RoleVO> voList = new ArrayList<>();
        for (SysRole role : resultPage.getRecords()) {
            RoleVO vo = new RoleVO();
            BeanUtils.copyProperties(role, vo);
            voList.add(vo);
        }

        return PageResult.of(resultPage.getTotal(), voList);
    }

    @Override
    public RoleVO selectRoleById(Long roleId) {
        SysRole role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        RoleVO vo = new RoleVO();
        BeanUtils.copyProperties(role, vo);
        return vo;
    }

    @Override
    public List<RoleVO> selectRoleAll() {
        LambdaQueryWrapper<SysRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRole::getStatus, "0");
        queryWrapper.orderByAsc(SysRole::getOrderNum);

        List<SysRole> roles = roleMapper.selectList(queryWrapper);
        List<RoleVO> voList = new ArrayList<>();
        for (SysRole role : roles) {
            RoleVO vo = new RoleVO();
            BeanUtils.copyProperties(role, vo);
            voList.add(vo);
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRole(RoleDTO roleDTO) {
        // 检查角色名称唯一性
        LambdaQueryWrapper<SysRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRole::getRoleName, roleDTO.getRoleName());
        if (roleMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException("角色名称'" + roleDTO.getRoleName() + "'已存在");
        }

        // 检查角色Key唯一性
        queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRole::getRoleKey, roleDTO.getRoleKey());
        if (roleMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException("角色标识'" + roleDTO.getRoleKey() + "'已存在");
        }

        SysRole role = new SysRole();
        BeanUtils.copyProperties(roleDTO, role);
        roleMapper.insert(role);

        // 插入角色-菜单关联
        if (!CollectionUtils.isEmpty(roleDTO.getMenuIds())) {
            for (Long menuId : roleDTO.getMenuIds()) {
                roleMenuMapper.insert(new SysRoleMenu(role.getRoleId(), menuId));
            }
        }

        log.info("新增角色成功: {}", roleDTO.getRoleName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(RoleDTO roleDTO) {
        SysRole existRole = roleMapper.selectById(roleDTO.getRoleId());
        if (existRole == null) {
            throw new BusinessException("角色不存在");
        }

        SysRole role = new SysRole();
        BeanUtils.copyProperties(roleDTO, role);
        roleMapper.updateById(role);

        // 更新菜单关联（先删后增）
        if (roleDTO.getMenuIds() != null) {
            roleMenuMapper.deleteByRoleId(roleDTO.getRoleId());
            for (Long menuId : roleDTO.getMenuIds()) {
                roleMenuMapper.insert(new SysRoleMenu(roleDTO.getRoleId(), menuId));
            }
        }

        log.info("修改角色成功: {}", roleDTO.getRoleName());
    }

    @Override
    public void deleteRole(Long roleId) {
        if (roleId == 1L) {
            throw new BusinessException("不允许删除超级管理员角色");
        }
        roleMapper.deleteById(roleId);
        // 同时删除角色-菜单关联
        roleMenuMapper.deleteByRoleId(roleId);
        log.info("删除角色成功: roleId={}", roleId);
    }
}
