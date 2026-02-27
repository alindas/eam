package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.SysRole;
import com.eam.system.dto.RoleDTO;
import com.eam.system.vo.RoleVO;

import java.util.List;

/**
 * 角色管理 Service接口
 */
public interface ISysRoleService extends IService<SysRole> {

    PageResult<RoleVO> selectRolePage(RoleDTO roleDTO);

    RoleVO selectRoleById(Long roleId);

    /** 查询所有角色列表（不分页，用于下拉选择） */
    List<RoleVO> selectRoleAll();

    void addRole(RoleDTO roleDTO);

    void updateRole(RoleDTO roleDTO);

    void deleteRole(Long roleId);
}
