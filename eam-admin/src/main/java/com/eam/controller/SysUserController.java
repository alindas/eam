package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.dto.UserDTO;
import com.eam.system.service.ISysUserService;
import com.eam.system.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 *
 * 【@PreAuthorize 注解 — 权限控制】
 * Spring Security提供的方法级权限控制注解。
 * @PreAuthorize("hasAuthority('system:user:list')") 表示：
 * 调用此方法前，检查当前用户是否拥有 'system:user:list' 权限。
 *
 * 权限标识格式：模块:功能:操作
 * 例如 system:user:list = 系统模块:用户功能:查询操作
 *
 * hasAuthority() 会与LoginUser中的permissions集合进行匹配。
 * 如果permissions包含 "*:*:*"（超级管理员），则拥有所有权限。
 */
@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final ISysUserService userService;

    /**
     * 分页查询用户列表
     * GET /api/system/user/list
     *
     * 【UserDTO既做查询条件又做分页参数】
     * UserDTO 继承了 PageQuery（包含pageNum/pageSize），
     * 同时包含username、status等查询条件字段。
     * Spring MVC会自动将URL参数映射到对象字段：
     * /list?pageNum=1&pageSize=10&username=admin
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:user:list')")
    public Result<PageResult<UserVO>> list(UserDTO userDTO) {
        PageResult<UserVO> pageResult = userService.selectUserPage(userDTO);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询用户详情
     * GET /api/system/user/{userId}
     *
     * 【@PathVariable 注解】
     * 从URL路径中提取参数。
     * /user/1 → userId = 1
     * /user/100 → userId = 100
     */
    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('system:user:query')")
    public Result<UserVO> getById(@PathVariable Long userId) {
        UserVO userVO = userService.selectUserById(userId);
        return Result.success(userVO);
    }

    /**
     * 新增用户
     * POST /api/system/user
     *
     * 【@Log 自定义注解】
     * 配合LogAspect切面，自动记录操作日志。
     * title：功能模块名称
     * businessType：操作类型（新增=1）
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:user:add')")
    @Log(title = "用户管理", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@Valid @RequestBody UserDTO userDTO) {
        userService.addUser(userDTO);
        return Result.successMsg("新增用户成功");
    }

    /**
     * 修改用户
     * PUT /api/system/user
     */
    @PutMapping
    @PreAuthorize("hasAuthority('system:user:edit')")
    @Log(title = "用户管理", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@Valid @RequestBody UserDTO userDTO) {
        userService.updateUser(userDTO);
        return Result.successMsg("修改用户成功");
    }

    /**
     * 删除用户
     * DELETE /api/system/user/{userId}
     */
    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAuthority('system:user:remove')")
    @Log(title = "用户管理", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return Result.successMsg("删除用户成功");
    }

    /**
     * 重置密码
     * PUT /api/system/user/resetPwd
     */
    @PutMapping("/resetPwd")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @Log(title = "用户管理", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> resetPwd(@RequestBody UserDTO userDTO) {
        userService.resetPassword(userDTO.getUserId(), userDTO.getPassword());
        return Result.successMsg("重置密码成功");
    }
}
