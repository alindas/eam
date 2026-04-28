package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.AssetRepair;
import com.eam.system.dto.AssetRepairDTO;

/**
 * 资产维修记录 Service接口
 */
public interface IAssetRepairService extends IService<AssetRepair> {

    /**
     * 分页查询维修记录
     */
    PageResult<AssetRepair> selectRepairPage(int pageNum, int pageSize, String status, Long assetId);

    /**
     * 新增维修记录（报修）
     */
    void addRepair(AssetRepairDTO dto);

    /**
     * 更新维修记录（维修过程中更新维修内容）
     */
    void updateRepair(AssetRepairDTO dto);

    /**
     * 完成维修
     */
    void completeRepair(Long repairId, AssetRepairDTO dto);

    /**
     * 维修验收
     */
    void acceptRepair(Long repairId, AssetRepairDTO dto);
}
