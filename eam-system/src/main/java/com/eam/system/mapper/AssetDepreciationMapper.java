package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.AssetDepreciation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 资产折旧记录 Mapper接口
 */
@Mapper
public interface AssetDepreciationMapper extends BaseMapper<AssetDepreciation> {

    /**
     * 查询某资产的折旧记录列表（按年月倒序）
     *
     * @param assetId 资产ID
     * @return 折旧记录列表
     */
    List<AssetDepreciation> selectByAssetId(@Param("assetId") Long assetId);
}
