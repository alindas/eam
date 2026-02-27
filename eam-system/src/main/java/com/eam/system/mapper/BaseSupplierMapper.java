package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.BaseSupplier;
import org.apache.ibatis.annotations.Mapper;

/**
 * 供应商 Mapper 接口
 *
 * 【回顾 BaseMapper<T>】
 * MyBatis Plus 提供的通用 Mapper，继承后自动拥有以下方法：
 * - insert(entity)         插入
 * - deleteById(id)         按ID删除（配合@TableLogic为逻辑删除）
 * - updateById(entity)     按ID更新
 * - selectById(id)         按ID查询
 * - selectList(wrapper)    条件查询列表
 * - selectPage(page, wrapper) 分页查询
 * - selectCount(wrapper)   统计数量
 *
 * 供应商的查询比较简单，通用方法足够，无需自定义 XML。
 */
@Mapper
public interface BaseSupplierMapper extends BaseMapper<BaseSupplier> {
}
