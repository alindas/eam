package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.AssetTransfer;
import com.eam.system.dto.AssetTransferDTO;

/**
 * 资产调拨 Service接口
 */
public interface IAssetTransferService extends IService<AssetTransfer> {

    /**
     * 分页查询调拨记录
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param status   审批状态（可选）
     * @return 分页结果
     */
    PageResult<AssetTransfer> selectTransferPage(int pageNum, int pageSize, String status);

    /**
     * 提交调拨申请
     *
     * @param dto 调拨申请数据
     */
    void applyTransfer(AssetTransferDTO dto);

    /**
     * 审批调拨申请
     *
     * @param dto 审批数据（包含transferId、status、approveRemark）
     */
    void approveTransfer(AssetTransferDTO dto);

    /**
     * 执行调拨（审批通过后，实际执行资产部门变更）
     *
     * @param transferId 调拨记录ID
     */
    void executeTransfer(Long transferId);
}
