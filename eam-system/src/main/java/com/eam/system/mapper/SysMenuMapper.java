package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * 菜单权限表 Mapper接口
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 根据用户ID查询菜单列表（用于构建前端菜单树）
     * 多表关联：sys_menu → sys_role_menu → sys_user_role → 按user_id过滤
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<SysMenu> selectMenusByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID查询权限标识集合
     * 返回类似 ["system:user:list", "system:user:add"] 的权限标识
     *
     * @param userId 用户ID
     * @return 权限标识集合
     */
    Set<String> selectPermsByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID查询菜单ID列表
     * 用于角色管理中回显已分配的菜单
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);
}
