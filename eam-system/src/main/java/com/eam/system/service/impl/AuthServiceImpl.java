package com.eam.system.service.impl;

import com.eam.common.constant.Constants;
import com.eam.common.exception.BusinessException;
import com.eam.framework.security.JwtUtils;
import com.eam.framework.security.LoginUser;
import com.eam.system.domain.SysUser;
import com.eam.system.dto.LoginDTO;
import com.eam.system.dto.RegisterDTO;
import com.eam.system.mapper.SysMenuMapper;
import com.eam.system.mapper.SysRoleMapper;
import com.eam.system.mapper.SysUserMapper;
import com.eam.system.service.IAuthService;
import com.eam.system.vo.LoginVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类
 *
 * 【@Service注解】
 * 标记这是一个Service层的Bean，Spring会自动扫描并注册。
 * 它是 @Component 的特化版本，语义更明确：这是业务逻辑层。
 *
 * Spring中的分层注解：
 * - @Controller：控制器层
 * - @Service：业务逻辑层
 * - @Repository：数据访问层（Mapper/DAO）
 * - @Component：通用组件
 *
 * 【Service实现类的命名规范】
 * 接口：IAuthService（I前缀表示Interface）
 * 实现类：AuthServiceImpl（Impl后缀表示Implementation）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    // ===== 通过构造方法注入依赖 =====
    // @RequiredArgsConstructor + final字段 = 自动生成构造方法并注入

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 用户登录
     *
     * 【登录流程】
     * 1. 根据用户名查询用户
     * 2. 验证密码是否正确
     * 3. 检查用户状态是否正常
     * 4. 查询用户的角色和权限
     * 5. 生成JWT Token
     * 6. 将用户信息缓存到Redis
     * 7. 返回Token和用户信息
     */
    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 1. 根据用户名查询用户
        // LambdaQueryWrapper 是MyBatis Plus的条件构造器，使用Lambda表达式构建查询条件
        // 好处：编译期检查，不会写错字段名
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, loginDTO.getUsername()); // WHERE username = ?
        SysUser user = userMapper.selectOne(queryWrapper);

        // 2. 用户不存在
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
            // 注意：不要提示"用户名不存在"，这会暴露哪些用户名已注册（安全考虑）
        }

        // 3. 验证密码
        // passwordEncoder.matches(原始密码, 加密密码) 验证密码是否匹配
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 4. 检查用户状态
        if (Constants.STATUS_DISABLE.equals(user.getStatus())) {
            throw new BusinessException("该用户已被停用，请联系管理员");
        }

        // 5. 查询用户的角色和权限
        Set<String> roleKeys = roleMapper.selectRoleKeysByUserId(user.getUserId());
        Set<String> permissions;

        // 超级管理员拥有所有权限
        if (Constants.SUPER_ADMIN_ID.equals(user.getUserId())) {
            permissions = new HashSet<>();
            permissions.add("*:*:*"); // 通配符表示所有权限
        } else {
            permissions = menuMapper.selectPermsByUserId(user.getUserId());
        }

        // 6. 生成JWT Token
        String token = jwtUtils.generateToken(user.getUserId(), user.getUsername());

        // 7. 构建LoginUser并缓存到Redis
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getUserId());
        loginUser.setUsername(user.getUsername());
        loginUser.setPassword(user.getPassword());
        loginUser.setDeptId(user.getDeptId());
        loginUser.setNickname(user.getNickname());
        loginUser.setPermissions(permissions);
        loginUser.setRoleKeys(roleKeys);

        // 存入Redis，过期时间24小时
        String redisKey = Constants.REDIS_TOKEN_PREFIX + user.getUserId();
        redisTemplate.opsForValue().set(redisKey, loginUser, 24, TimeUnit.HOURS);

        // 8. 构建响应VO
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(user.getUserId());
        loginVO.setUsername(user.getUsername());
        loginVO.setNickname(user.getNickname());
        loginVO.setAvatar(user.getAvatar());
        loginVO.setRoles(roleKeys);
        loginVO.setPermissions(permissions);

        log.info("用户登录成功: {}", user.getUsername());
        return loginVO;
    }

    /**
     * 用户注册
     */
    @Override
    public void register(RegisterDTO registerDTO) {
        // 1. 检查两次密码是否一致
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        // 2. 检查用户名是否已存在
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, registerDTO.getUsername());
        if (userMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException("用户名'" + registerDTO.getUsername() + "'已存在");
        }

        // 3. 创建用户并加密密码
        SysUser user = new SysUser();
        user.setUsername(registerDTO.getUsername());
        // 使用BCrypt加密密码（不存储明文密码）
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname() != null ? registerDTO.getNickname() : registerDTO.getUsername());
        user.setStatus(Constants.STATUS_NORMAL);

        // 4. 插入数据库
        userMapper.insert(user);

        log.info("用户注册成功: {}", registerDTO.getUsername());
    }

    /**
     * 用户登出
     * 从Redis中删除用户信息，使Token失效
     */
    @Override
    public void logout(Long userId) {
        String redisKey = Constants.REDIS_TOKEN_PREFIX + userId;
        redisTemplate.delete(redisKey);
        log.info("用户登出成功: userId={}", userId);
    }

    /**
     * 获取当前登录用户信息
     */
    @Override
    public LoginVO getUserInfo(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        Set<String> roleKeys = roleMapper.selectRoleKeysByUserId(userId);
        Set<String> permissions;
        if (Constants.SUPER_ADMIN_ID.equals(userId)) {
            permissions = new HashSet<>();
            permissions.add("*:*:*");
        } else {
            permissions = menuMapper.selectPermsByUserId(userId);
        }

        LoginVO loginVO = new LoginVO();
        loginVO.setUserId(user.getUserId());
        loginVO.setUsername(user.getUsername());
        loginVO.setNickname(user.getNickname());
        loginVO.setAvatar(user.getAvatar());
        loginVO.setRoles(roleKeys);
        loginVO.setPermissions(permissions);
        return loginVO;
    }
}
