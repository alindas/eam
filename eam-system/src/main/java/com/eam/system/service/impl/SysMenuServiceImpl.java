package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.constant.Constants;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.SysMenu;
import com.eam.system.dto.MenuDTO;
import com.eam.system.mapper.SysMenuMapper;
import com.eam.system.service.ISysMenuService;
import com.eam.system.vo.MenuVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单管理 Service实现类
 *
 * 菜单管理的核心功能是将扁平的菜单数据构建为树形结构
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements ISysMenuService {

    private final SysMenuMapper menuMapper;

    /**
     * 查询所有菜单并构建树形结构
     */
    @Override
    public List<MenuVO> selectMenuTree() {
        // 查询所有菜单，按parent_id和order_num排序
        LambdaQueryWrapper<SysMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysMenu::getStatus, Constants.STATUS_NORMAL);
        queryWrapper.orderByAsc(SysMenu::getParentId, SysMenu::getOrderNum);
        List<SysMenu> menuList = menuMapper.selectList(queryWrapper);

        // 将实体列表转换为VO列表
        List<MenuVO> menuVOList = menuList.stream().map(menu -> {
            MenuVO vo = new MenuVO();
            BeanUtils.copyProperties(menu, vo);
            return vo;
        }).collect(Collectors.toList());

        // 构建树形结构
        return buildTree(menuVOList);
    }

    /**
     * 根据用户ID查询菜单树
     */
    @Override
    public List<MenuVO> selectMenuTreeByUserId(Long userId) {
        List<SysMenu> menuList;

        // 超级管理员可以看到所有菜单
        if (Constants.SUPER_ADMIN_ID.equals(userId)) {
            LambdaQueryWrapper<SysMenu> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SysMenu::getStatus, Constants.STATUS_NORMAL);
            // 只查目录和菜单，不查按钮（按钮不在前端菜单中显示）
            queryWrapper.in(SysMenu::getMenuType, Constants.MENU_TYPE_DIR, Constants.MENU_TYPE_MENU);
            queryWrapper.orderByAsc(SysMenu::getParentId, SysMenu::getOrderNum);
            menuList = menuMapper.selectList(queryWrapper);
        } else {
            menuList = menuMapper.selectMenusByUserId(userId);
            // 过滤掉按钮类型
            menuList = menuList.stream()
                    .filter(m -> !Constants.MENU_TYPE_BUTTON.equals(m.getMenuType()))
                    .collect(Collectors.toList());
        }

        List<MenuVO> menuVOList = menuList.stream().map(menu -> {
            MenuVO vo = new MenuVO();
            BeanUtils.copyProperties(menu, vo);
            return vo;
        }).collect(Collectors.toList());

        return buildTree(menuVOList);
    }

    @Override
    public void addMenu(MenuDTO menuDTO) {
        SysMenu menu = new SysMenu();
        BeanUtils.copyProperties(menuDTO, menu);
        menuMapper.insert(menu);
        log.info("新增菜单成功: {}", menuDTO.getMenuName());
    }

    @Override
    public void updateMenu(MenuDTO menuDTO) {
        // 不能将自己设为自己的父菜单
        if (menuDTO.getMenuId().equals(menuDTO.getParentId())) {
            throw new BusinessException("修改失败，上级菜单不能是自己");
        }
        SysMenu menu = new SysMenu();
        BeanUtils.copyProperties(menuDTO, menu);
        menuMapper.updateById(menu);
        log.info("修改菜单成功: {}", menuDTO.getMenuName());
    }

    @Override
    public void deleteMenu(Long menuId) {
        // 检查是否有子菜单
        LambdaQueryWrapper<SysMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysMenu::getParentId, menuId);
        if (menuMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException("存在子菜单，不允许删除");
        }
        menuMapper.deleteById(menuId);
        log.info("删除菜单成功: menuId={}", menuId);
    }

    @Override
    public List<Long> selectMenuIdsByRoleId(Long roleId) {
        return menuMapper.selectMenuIdsByRoleId(roleId);
    }

    /**
     * 将扁平列表构建为树形结构
     *
     * 【算法思路】
     * 1. 找出所有顶级节点（parentId == 0）
     * 2. 递归为每个节点查找子节点
     *
     * 时间复杂度：O(n^2)，数据量不大时可以接受
     * 如果数据量大，可以用Map优化为O(n)
     */
    private List<MenuVO> buildTree(List<MenuVO> allMenus) {
        List<MenuVO> rootMenus = new ArrayList<>();

        for (MenuVO menu : allMenus) {
            // 顶级菜单（parentId为0或null）
            if (menu.getParentId() == null || menu.getParentId() == 0L) {
                // 递归设置子节点
                menu.setChildren(getChildren(menu.getMenuId(), allMenus));
                rootMenus.add(menu);
            }
        }
        return rootMenus;
    }

    /**
     * 递归获取子菜单
     *
     * 【递归（Recursion）】
     * 方法调用自身的编程技巧，适合处理树形数据。
     * 关键：必须有终止条件（没有子节点时停止递归）
     */
    private List<MenuVO> getChildren(Long parentId, List<MenuVO> allMenus) {
        List<MenuVO> children = new ArrayList<>();
        for (MenuVO menu : allMenus) {
            if (parentId.equals(menu.getParentId())) {
                // 递归查找当前节点的子节点
                menu.setChildren(getChildren(menu.getMenuId(), allMenus));
                children.add(menu);
            }
        }
        return children;
    }
}
