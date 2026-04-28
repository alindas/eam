package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.Result;
import com.eam.framework.security.LoginUser;
import com.eam.system.dto.MenuDTO;
import com.eam.system.service.ISysMenuService;
import com.eam.system.vo.MenuVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/system/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final ISysMenuService menuService;

    /**
     * 查询菜单树（所有菜单，用于菜单管理页面）
     */
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:menu:list')")
    public Result<List<MenuVO>> tree() {
        List<MenuVO> menuTree = menuService.selectMenuTree();
        return Result.success(menuTree);
    }

    /**
     * 查询当前用户的菜单树（用于前端动态路由/侧边栏菜单）
     */
    @GetMapping("/userMenuTree")
    public Result<List<MenuVO>> userMenuTree() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        List<MenuVO> menuTree = menuService.selectMenuTreeByUserId(loginUser.getUserId());
        return Result.success(menuTree);
    }

    /** 新增菜单 */
    @PostMapping
    @PreAuthorize("hasAuthority('system:menu:add')")
    @Log(title = "菜单管理", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@Valid @RequestBody MenuDTO menuDTO) {
        menuService.addMenu(menuDTO);
        return Result.successMsg("新增菜单成功");
    }

    /** 修改菜单 */
    @PutMapping
    @PreAuthorize("hasAuthority('system:menu:edit')")
    @Log(title = "菜单管理", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@Valid @RequestBody MenuDTO menuDTO) {
        menuService.updateMenu(menuDTO);
        return Result.successMsg("修改菜单成功");
    }

    /** 删除菜单 */
    @DeleteMapping("/{menuId}")
    @PreAuthorize("hasAuthority('system:menu:remove')")
    @Log(title = "菜单管理", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long menuId) {
        menuService.deleteMenu(menuId);
        return Result.successMsg("删除菜单成功");
    }
}
