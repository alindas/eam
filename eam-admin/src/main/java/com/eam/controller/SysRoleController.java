package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.dto.RoleDTO;
import com.eam.system.service.ISysMenuService;
import com.eam.system.service.ISysRoleService;
import com.eam.system.vo.RoleVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/system/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final ISysRoleService roleService;
    private final ISysMenuService menuService;

    /** 分页查询角色列表 */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:role:list')")
    public Result<PageResult<RoleVO>> list(RoleDTO roleDTO) {
        PageResult<RoleVO> pageResult = roleService.selectRolePage(roleDTO);
        return Result.success(pageResult);
    }

    /** 查询所有角色（用于下拉选择，不分页） */
    @GetMapping("/all")
    public Result<List<RoleVO>> all() {
        List<RoleVO> roles = roleService.selectRoleAll();
        return Result.success(roles);
    }

    /** 查询角色详情 */
    @GetMapping("/{roleId}")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<RoleVO> getById(@PathVariable Long roleId) {
        RoleVO roleVO = roleService.selectRoleById(roleId);
        return Result.success(roleVO);
    }

    /** 查询角色已分配的菜单ID列表 */
    @GetMapping("/{roleId}/menuIds")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<List<Long>> getMenuIds(@PathVariable Long roleId) {
        List<Long> menuIds = menuService.selectMenuIdsByRoleId(roleId);
        return Result.success(menuIds);
    }

    /** 新增角色 */
    @PostMapping
    @PreAuthorize("hasAuthority('system:role:add')")
    @Log(title = "角色管理", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@Valid @RequestBody RoleDTO roleDTO) {
        roleService.addRole(roleDTO);
        return Result.successMsg("新增角色成功");
    }

    /** 修改角色 */
    @PutMapping
    @PreAuthorize("hasAuthority('system:role:edit')")
    @Log(title = "角色管理", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@Valid @RequestBody RoleDTO roleDTO) {
        roleService.updateRole(roleDTO);
        return Result.successMsg("修改角色成功");
    }

    /** 删除角色 */
    @DeleteMapping("/{roleId}")
    @PreAuthorize("hasAuthority('system:role:remove')")
    @Log(title = "角色管理", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long roleId) {
        roleService.deleteRole(roleId);
        return Result.successMsg("删除角色成功");
    }
}
