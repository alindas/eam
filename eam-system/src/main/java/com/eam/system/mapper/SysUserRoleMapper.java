package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.SysUserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户-角色关联表 Mapper接口
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    /**
     * 根据用户ID删除所有角色关联
     * 在重新分配角色时使用：先删除旧的关联，再插入新的
     *
     * @param userId 用户ID
     * @return 删除的行数
     */
    int deleteByUserId(@Param("userId") Long userId);
}
