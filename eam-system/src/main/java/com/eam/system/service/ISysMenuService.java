package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.system.domain.SysMenu;
import com.eam.system.dto.MenuDTO;
import com.eam.system.vo.MenuVO;

import java.util.List;

/**
 * 菜单管理 Service接口
 */
public interface ISysMenuService extends IService<SysMenu> {

    /**
     * 查询菜单树形列表
     *
     * @return 树形菜单列表
     */
    List<MenuVO> selectMenuTree();

    /**
     * 根据用户ID查询菜单树（只返回该用户有权限的菜单）
     *
     * @param userId 用户ID
     * @return 树形菜单列表
     */
    List<MenuVO> selectMenuTreeByUserId(Long userId);

    void addMenu(MenuDTO menuDTO);

    void updateMenu(MenuDTO menuDTO);

    void deleteMenu(Long menuId);

    /**
     * 根据角色ID查询已分配的菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> selectMenuIdsByRoleId(Long roleId);
}
