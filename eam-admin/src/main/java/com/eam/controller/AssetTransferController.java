package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.AssetTransfer;
import com.eam.system.dto.AssetTransferDTO;
import com.eam.system.service.IAssetTransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 资产调拨控制器
 *
 * 【调拨流程对应的API】
 *   申请 → POST   /asset/transfer/apply
 *   审批 → PUT    /asset/transfer/approve
 *   执行 → PUT    /asset/transfer/execute/{transferId}
 *   列表 → GET    /asset/transfer/list
 *
 * 这3个操作对应调拨流程的3个阶段，
 * 每个阶段由不同角色的用户操作。
 */
@RestController
@RequestMapping("/asset/transfer")
@RequiredArgsConstructor
public class AssetTransferController {

    private final IAssetTransferService transferService;

    /**
     * 查询调拨记录列表
     * GET /api/asset/transfer/list
     *
     * @param pageNum  页码（默认1）
     * @param pageSize 每页条数（默认10）
     * @param status   状态筛选（可选）
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('asset:transfer:list')")
    public Result<PageResult<AssetTransfer>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        PageResult<AssetTransfer> pageResult = transferService.selectTransferPage(pageNum, pageSize, status);
        return Result.success(pageResult);
    }

    /**
     * 提交调拨申请
     * POST /api/asset/transfer/apply
     *
     * 前端需要传入：assetId（必填）、toDeptId（必填）、toLocation、toCustodianId、transferReason
     */
    @PostMapping("/apply")
    @PreAuthorize("hasAuthority('asset:transfer:add')")
    @Log(title = "资产调拨", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> apply(@Valid @RequestBody AssetTransferDTO dto) {
        transferService.applyTransfer(dto);
        return Result.successMsg("调拨申请提交成功");
    }

    /**
     * 审批调拨申请
     * PUT /api/asset/transfer/approve
     *
     * 前端需要传入：transferId（必填）、status（1=通过 2=驳回）、approveRemark
     */
    @PutMapping("/approve")
    @PreAuthorize("hasAuthority('asset:transfer:approve')")
    @Log(title = "资产调拨审批", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> approve(@RequestBody AssetTransferDTO dto) {
        transferService.approveTransfer(dto);
        return Result.successMsg("审批完成");
    }

    /**
     * 执行调拨
     * PUT /api/asset/transfer/execute/{transferId}
     *
     * 审批通过后，执行实际的资产部门变更。
     * 该操作会同时更新资产表的部门、位置、保管人信息。
     */
    @PutMapping("/execute/{transferId}")
    @PreAuthorize("hasAuthority('asset:transfer:execute')")
    @Log(title = "执行调拨", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> execute(@PathVariable Long transferId) {
        transferService.executeTransfer(transferId);
        return Result.successMsg("调拨执行成功");
    }
}
