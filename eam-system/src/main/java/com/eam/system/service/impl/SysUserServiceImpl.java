package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.exception.BusinessException;
import com.eam.system.domain.SysDept;
import com.eam.system.domain.SysRole;
import com.eam.system.domain.SysUser;
import com.eam.system.domain.SysUserRole;
import com.eam.system.dto.UserDTO;
import com.eam.system.mapper.SysDeptMapper;
import com.eam.system.mapper.SysRoleMapper;
import com.eam.system.mapper.SysUserMapper;
import com.eam.system.mapper.SysUserRoleMapper;
import com.eam.system.service.ISysUserService;
import com.eam.system.vo.RoleVO;
import com.eam.system.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户管理 Service实现类
 *
 * 【ServiceImpl<M, T>】
 * MyBatis Plus提供的Service实现基类：
 * - M：Mapper接口类型
 * - T：实体类类型
 *
 * 继承ServiceImpl后自动获得IService定义的所有方法的默认实现，
 * 我们只需要实现自定义的业务方法。
 *
 * 【@Transactional 事务注解】
 * 数据库事务保证一组操作要么全部成功，要么全部回滚。
 * 例如：新增用户时需要同时插入user表和user_role关联表，
 * 如果关联表插入失败，user表的数据也要回滚。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final SysDeptMapper deptMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 分页查询用户列表
     *
     * 【MyBatis Plus分页查询】
     * 1. 创建Page对象，指定页码和每页大小
     * 2. 构建查询条件（LambdaQueryWrapper）
     * 3. 调用selectPage方法
     * 4. Page对象中包含了总数和当前页数据
     */
    @Override
    public PageResult<UserVO> selectUserPage(UserDTO userDTO) {
        // 创建分页对象（MyBatis Plus的分页插件会自动处理LIMIT）
        Page<SysUser> page = new Page<>(userDTO.getPageNum(), userDTO.getPageSize());

        // 构建查询条件
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        // 模糊查询用户名（如果前端传了username参数）
        // StringUtils.hasText() 判断字符串非空
        // .like() 生成SQL：WHERE username LIKE '%xxx%'
        queryWrapper.like(StringUtils.hasText(userDTO.getUsername()), SysUser::getUsername, userDTO.getUsername());
        // 精确查询状态
        queryWrapper.eq(StringUtils.hasText(userDTO.getStatus()), SysUser::getStatus, userDTO.getStatus());
        // 按部门筛选
        queryWrapper.eq(userDTO.getDeptId() != null, SysUser::getDeptId, userDTO.getDeptId());
        // 按创建时间倒序排列（最新的在前面）
        queryWrapper.orderByDesc(SysUser::getCreateTime);

        // 执行分页查询
        Page<SysUser> resultPage = userMapper.selectPage(page, queryWrapper);

        // 将实体转换为VO（不暴露密码等敏感字段）
        List<UserVO> voList = new ArrayList<>();
        for (SysUser user : resultPage.getRecords()) {
            UserVO vo = convertToVO(user);
            voList.add(vo);
        }

        return PageResult.of(resultPage.getTotal(), voList);
    }

    @Override
    public UserVO selectUserById(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        UserVO vo = convertToVO(user);
        // 查询用户的角色
        List<SysRole> roles = roleMapper.selectRolesByUserId(userId);
        List<RoleVO> roleVOs = roles.stream().map(role -> {
            RoleVO roleVO = new RoleVO();
            BeanUtils.copyProperties(role, roleVO);
            return roleVO;
        }).toList();
        vo.setRoles(roleVOs);
        return vo;
    }

    /**
     * 新增用户
     *
     * 【@Transactional 详解】
     * 标注此注解的方法会在数据库事务中执行：
     * - 方法正常执行完毕 → 自动提交事务（commit）
     * - 方法抛出RuntimeException → 自动回滚事务（rollback）
     *
     * 本方法涉及两张表的操作（user + user_role），必须用事务保证一致性
     */
    @Override
    @Transactional(rollbackFor = Exception.class)  // rollbackFor指定哪些异常触发回滚
    public void addUser(UserDTO userDTO) {
        // 1. 检查用户名唯一性
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, userDTO.getUsername());
        if (userMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException("用户名'" + userDTO.getUsername() + "'已存在");
        }

        // 2. 创建用户实体
        SysUser user = new SysUser();
        // BeanUtils.copyProperties(源对象, 目标对象)
        // 自动将同名属性的值从源对象复制到目标对象
        BeanUtils.copyProperties(userDTO, user);
        // 密码加密
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));

        // 3. 插入用户记录
        userMapper.insert(user);

        // 4. 插入用户-角色关联
        if (!CollectionUtils.isEmpty(userDTO.getRoleIds())) {
            for (Long roleId : userDTO.getRoleIds()) {
                SysUserRole userRole = new SysUserRole(user.getUserId(), roleId);
                userRoleMapper.insert(userRole);
            }
        }

        log.info("新增用户成功: {}", userDTO.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserDTO userDTO) {
        // 1. 检查用户是否存在
        SysUser existUser = userMapper.selectById(userDTO.getUserId());
        if (existUser == null) {
            throw new BusinessException("用户不存在");
        }

        // 2. 不允许修改超级管理员
        if (Constants.SUPER_ADMIN_ID.equals(userDTO.getUserId())) {
            throw new BusinessException("不允许修改超级管理员");
        }

        // 3. 更新用户信息
        SysUser user = new SysUser();
        BeanUtils.copyProperties(userDTO, user);
        user.setPassword(null); // 密码不在这里修改
        userMapper.updateById(user);

        // 4. 更新角色关联（先删后增）
        if (userDTO.getRoleIds() != null) {
            userRoleMapper.deleteByUserId(userDTO.getUserId());
            for (Long roleId : userDTO.getRoleIds()) {
                SysUserRole userRole = new SysUserRole(userDTO.getUserId(), roleId);
                userRoleMapper.insert(userRole);
            }
        }

        log.info("修改用户成功: {}", userDTO.getUsername());
    }

    @Override
    public void deleteUser(Long userId) {
        if (Constants.SUPER_ADMIN_ID.equals(userId)) {
            throw new BusinessException("不允许删除超级管理员");
        }
        // MyBatis Plus的逻辑删除：实际执行的是UPDATE SET del_flag='1'
        userMapper.deleteById(userId);
        log.info("删除用户成功: userId={}", userId);
    }

    @Override
    public void resetPassword(Long userId, String password) {
        SysUser user = new SysUser();
        user.setUserId(userId);
        user.setPassword(passwordEncoder.encode(password));
        userMapper.updateById(user);
        log.info("重置密码成功: userId={}", userId);
    }

    /**
     * 实体转VO的私有方法
     */
    private UserVO convertToVO(SysUser user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        // 查询部门名称
        if (user.getDeptId() != null) {
            SysDept dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getDeptName());
            }
        }
        return vo;
    }
}
