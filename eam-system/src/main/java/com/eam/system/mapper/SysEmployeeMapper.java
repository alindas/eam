package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.SysEmployee;
import org.apache.ibatis.annotations.Mapper;

/**
 * 员工表 Mapper接口
 */
@Mapper
public interface SysEmployeeMapper extends BaseMapper<SysEmployee> {
}
