package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * 角色表 Mapper接口
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    /**
     * 根据用户ID查询该用户拥有的角色列表
     * 这是一个多表关联查询，需要在XML中写SQL：
     * sys_role JOIN sys_user_role ON role_id WHERE user_id = ?
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    List<SysRole> selectRolesByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID查询角色权限标识集合
     *
     * @param userId 用户ID
     * @return 角色Key集合（如：["admin", "asset_manager"]）
     */
    Set<String> selectRoleKeysByUserId(@Param("userId") Long userId);
}
