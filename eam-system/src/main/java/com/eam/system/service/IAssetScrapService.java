package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.AssetScrap;
import com.eam.system.dto.AssetScrapDTO;

/**
 * 资产报废 Service接口
 */
public interface IAssetScrapService extends IService<AssetScrap> {

    /**
     * 分页查询报废记录
     */
    PageResult<AssetScrap> selectScrapPage(int pageNum, int pageSize, String status);

    /**
     * 提交报废申请
     */
    void applyScrap(AssetScrapDTO dto);

    /**
     * 审批报废申请
     */
    void approveScrap(AssetScrapDTO dto);

    /**
     * 执行报废（审批通过后，更新资产状态为已报废）
     */
    void executeScrap(Long scrapId);
}
