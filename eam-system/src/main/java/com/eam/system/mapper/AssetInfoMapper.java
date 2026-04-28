package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.AssetInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 资产信息 Mapper接口
 *
 * 【Mapper接口的作用】
 * Mapper是MyBatis Plus中数据访问层（DAO）的实现方式。
 * 继承 BaseMapper<AssetInfo> 后，自动获得以下CRUD方法：
 * - insert(entity)          插入一条记录
 * - deleteById(id)          根据ID删除（逻辑删除）
 * - updateById(entity)      根据ID更新
 * - selectById(id)          根据ID查询
 * - selectList(wrapper)     条件查询列表
 * - selectPage(page, wrapper) 分页查询
 * - selectCount(wrapper)    查询数量
 *
 * 如果需要复杂的多表关联查询，可以在这里定义方法，
 * 然后在对应的XML文件中编写SQL语句。
 */
@Mapper
public interface AssetInfoMapper extends BaseMapper<AssetInfo> {

    /**
     * 根据资产编码查询资产
     * 该方法在对应的XML中实现SQL
     *
     * @param assetCode 资产编码
     * @return 资产信息
     */
    AssetInfo selectByAssetCode(@Param("assetCode") String assetCode);
}
