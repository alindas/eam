package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.SysUser;
import com.eam.system.dto.UserDTO;
import com.eam.system.vo.UserVO;

/**
 * 用户管理 Service接口
 *
 * 【IService<T> 接口】
 * MyBatis Plus提供的Service层基础接口，内置了大量常用方法：
 * - save(T entity)：保存一条数据
 * - saveBatch(Collection)：批量保存
 * - removeById(id)：根据ID删除
 * - updateById(T entity)：根据ID更新
 * - getById(id)：根据ID查询
 * - list()：查询所有
 * - list(Wrapper)：条件查询
 * - page(Page, Wrapper)：分页查询
 * 等等
 *
 * 继承IService后，这些方法自动可用，不需要重复定义。
 * 我们只需要定义业务特有的方法。
 */
public interface ISysUserService extends IService<SysUser> {

    /**
     * 分页查询用户列表
     *
     * @param userDTO 查询参数（包含分页参数和筛选条件）
     * @return 分页结果
     */
    PageResult<UserVO> selectUserPage(UserDTO userDTO);

    /**
     * 根据ID查询用户详情（含角色信息）
     *
     * @param userId 用户ID
     * @return 用户详情VO
     */
    UserVO selectUserById(Long userId);

    /**
     * 新增用户
     *
     * @param userDTO 用户信息
     */
    void addUser(UserDTO userDTO);

    /**
     * 修改用户
     *
     * @param userDTO 用户信息
     */
    void updateUser(UserDTO userDTO);

    /**
     * 删除用户（逻辑删除）
     *
     * @param userId 用户ID
     */
    void deleteUser(Long userId);

    /**
     * 重置密码
     *
     * @param userId   用户ID
     * @param password 新密码
     */
    void resetPassword(Long userId, String password);
}
