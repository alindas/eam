package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.AssetTransfer;
import org.apache.ibatis.annotations.Mapper;

/**
 * 资产调拨记录 Mapper接口
 */
@Mapper
public interface AssetTransferMapper extends BaseMapper<AssetTransfer> {
}
