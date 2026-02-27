package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表 Mapper接口
 *
 * 【Mapper接口是什么？】
 * Mapper是MyBatis中的概念，用于定义数据库操作方法。
 * 每个Mapper接口对应一张数据库表。
 *
 * 【BaseMapper<T> 的强大之处】
 * MyBatis Plus的BaseMapper已经内置了大量常用方法，继承它就自动拥有：
 * - insert(T entity)：插入一条数据
 * - deleteById(id)：根据ID删除
 * - updateById(T entity)：根据ID更新
 * - selectById(id)：根据ID查询
 * - selectList(Wrapper)：条件查询列表
 * - selectPage(Page, Wrapper)：分页查询
 * - selectCount(Wrapper)：统计数量
 * 等等20+个常用方法，不需要写任何SQL！
 *
 * 【@Mapper注解】
 * 标记这是一个MyBatis Mapper接口。
 * 虽然我们在MyBatisPlusConfig中配置了@MapperScan，但加上@Mapper更明确。
 *
 * 如果有复杂的SQL查询（多表关联等），可以：
 * 1. 在接口中定义方法
 * 2. 在对应的XML文件中写SQL
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    // 简单的CRUD操作由BaseMapper提供，无需额外定义
    // 如需复杂查询，在此添加方法并在 mapper/SysUserMapper.xml 中编写SQL
}
