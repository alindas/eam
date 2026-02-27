package com.eam.system.service;

import com.eam.system.dto.LoginDTO;
import com.eam.system.dto.RegisterDTO;
import com.eam.system.vo.LoginVO;

/**
 * 认证服务接口
 *
 * 【接口（Interface）的作用】
 * 接口定义了"能做什么"（方法签名），但不定义"怎么做"（实现细节）。
 * 实现类负责具体的实现逻辑。
 *
 * 为什么要用接口？（面向接口编程）
 * 1. 解耦：Controller只依赖接口，不关心具体实现
 * 2. 可替换：可以方便地切换不同的实现（如更换认证方式）
 * 3. 可测试：方便写单元测试（可以用Mock替代真实实现）
 * 4. 规范：接口是一种契约，规定了Service层必须提供哪些功能
 */
public interface IAuthService {

    /**
     * 用户登录
     *
     * @param loginDTO 登录参数（用户名、密码）
     * @return 登录成功后的响应信息（包含Token）
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 用户注册
     *
     * @param registerDTO 注册参数
     */
    void register(RegisterDTO registerDTO);

    /**
     * 用户登出
     * 将Token加入黑名单（Redis中删除用户信息）
     *
     * @param userId 用户ID
     */
    void logout(Long userId);

    /**
     * 获取当前登录用户信息
     *
     * @param userId 用户ID
     * @return 用户信息（含权限）
     */
    LoginVO getUserInfo(Long userId);
}
