package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.AssetBorrow;
import com.eam.system.dto.AssetBorrowDTO;

/**
 * 资产借用 Service接口
 */
public interface IAssetBorrowService extends IService<AssetBorrow> {

    /**
     * 分页查询借用记录
     */
    PageResult<AssetBorrow> selectBorrowPage(int pageNum, int pageSize, String status);

    /**
     * 提交借用申请
     */
    void applyBorrow(AssetBorrowDTO dto);

    /**
     * 审批借用申请
     */
    void approveBorrow(AssetBorrowDTO dto);

    /**
     * 归还资产
     */
    void returnAsset(AssetBorrowDTO dto);
}
