package com.eam.controller;

import com.eam.common.core.Result;
import com.eam.framework.security.LoginUser;
import com.eam.system.dto.LoginDTO;
import com.eam.system.dto.RegisterDTO;
import com.eam.system.service.IAuthService;
import com.eam.system.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 *
 * 【@RestController 注解】
 * @RestController = @Controller + @ResponseBody
 * - @Controller：标记这是一个控制器
 * - @ResponseBody：方法返回值直接作为HTTP响应体（自动序列化为JSON）
 *
 * 【@RequestMapping 注解】
 * 定义控制器的基础路径。
 * 配合application.yml的context-path=/api，
 * 完整路径为：http://localhost:8080/api/auth/xxx
 *
 * 【RESTful API 设计规范】
 * - POST：创建资源（登录、注册）
 * - GET：查询资源
 * - PUT：更新资源
 * - DELETE：删除资源
 *
 * 【@Valid 注解】
 * 触发参数校验，配合DTO中的 @NotBlank、@Size 等注解使用。
 * 如果校验失败，会被GlobalExceptionHandler捕获并返回错误信息。
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;

    /**
     * 用户登录
     *
     * POST /api/auth/login
     *
     * 【@RequestBody】
     * 从HTTP请求体中读取JSON数据，并自动反序列化为Java对象。
     * 前端发送的JSON：{"username": "admin", "password": "admin123"}
     * 会自动映射到LoginDTO对象的对应字段。
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = authService.login(loginDTO);
        return Result.success("登录成功", loginVO);
    }

    /**
     * 用户注册
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        authService.register(registerDTO);
        return Result.successMsg("注册成功");
    }

    /**
     * 用户登出
     * POST /api/auth/logout
     *
     * 需要登录后才能调用（带Token请求）
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        // 从SecurityContext中获取当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            LoginUser loginUser = (LoginUser) authentication.getPrincipal();
            authService.logout(loginUser.getUserId());
        }
        return Result.successMsg("登出成功");
    }

    /**
     * 获取当前用户信息
     * GET /api/auth/info
     */
    @GetMapping("/info")
    public Result<LoginVO> getUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        LoginVO loginVO = authService.getUserInfo(loginUser.getUserId());
        return Result.success(loginVO);
    }
}
