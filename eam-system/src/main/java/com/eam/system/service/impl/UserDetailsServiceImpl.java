package com.eam.system.service.impl;

import com.eam.common.constant.Constants;
import com.eam.framework.security.LoginUser;
import com.eam.system.domain.SysUser;
import com.eam.system.mapper.SysMenuMapper;
import com.eam.system.mapper.SysRoleMapper;
import com.eam.system.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

/**
 * UserDetailsService 实现类
 *
 * 【UserDetailsService接口】
 * Spring Security的核心接口之一。
 * 当用户登录时，Security会调用 loadUserByUsername() 方法加载用户信息。
 *
 * 虽然我们在AuthServiceImpl中自己实现了登录逻辑，
 * 但仍然需要提供这个实现，因为Security内部可能会用到它。
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;

    /**
     * 根据用户名加载用户信息
     *
     * @param username 用户名
     * @return UserDetails对象（我们的LoginUser实现了这个接口）
     * @throws UsernameNotFoundException 用户不存在时抛出
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, username);
        SysUser user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            throw new UsernameNotFoundException("用户'" + username + "'不存在");
        }

        if (Constants.STATUS_DISABLE.equals(user.getStatus())) {
            throw new UsernameNotFoundException("用户'" + username + "'已被停用");
        }

        // 查询角色和权限
        Set<String> roleKeys = roleMapper.selectRoleKeysByUserId(user.getUserId());
        Set<String> permissions;
        if (Constants.SUPER_ADMIN_ID.equals(user.getUserId())) {
            permissions = new HashSet<>();
            permissions.add("*:*:*");
        } else {
            permissions = menuMapper.selectPermsByUserId(user.getUserId());
        }

        // 构建LoginUser
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getUserId());
        loginUser.setUsername(user.getUsername());
        loginUser.setPassword(user.getPassword());
        loginUser.setDeptId(user.getDeptId());
        loginUser.setNickname(user.getNickname());
        loginUser.setPermissions(permissions);
        loginUser.setRoleKeys(roleKeys);

        return loginUser;
    }
}
