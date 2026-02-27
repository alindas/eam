package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.AssetBorrow;
import org.apache.ibatis.annotations.Mapper;

/**
 * 资产借用记录 Mapper接口
 */
@Mapper
public interface AssetBorrowMapper extends BaseMapper<AssetBorrow> {
}
