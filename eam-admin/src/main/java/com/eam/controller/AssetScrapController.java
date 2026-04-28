package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.AssetScrap;
import com.eam.system.dto.AssetScrapDTO;
import com.eam.system.service.IAssetScrapService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 资产报废控制器
 *
 * 【报废流程对应的API】
 *   申请报废 → POST   /asset/scrap/apply
 *   审批     → PUT    /asset/scrap/approve
 *   执行报废 → PUT    /asset/scrap/execute/{scrapId}
 *   列表     → GET    /asset/scrap/list
 *
 * 报废是资产生命周期的最后一个环节。
 * 执行报废后，资产状态变为"已报废"，不再参与折旧计算。
 */
@RestController
@RequestMapping("/asset/scrap")
@RequiredArgsConstructor
public class AssetScrapController {

    private final IAssetScrapService scrapService;

    /**
     * 查询报废记录列表
     * GET /api/asset/scrap/list
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('asset:scrap:list')")
    public Result<PageResult<AssetScrap>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        PageResult<AssetScrap> pageResult = scrapService.selectScrapPage(pageNum, pageSize, status);
        return Result.success(pageResult);
    }

    /**
     * 提交报废申请
     * POST /api/asset/scrap/apply
     *
     * 前端传入：assetId（必填）、scrapReason、scrapType、scrapValue、scrapDate
     */
    @PostMapping("/apply")
    @PreAuthorize("hasAuthority('asset:scrap:add')")
    @Log(title = "资产报废", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> apply(@Valid @RequestBody AssetScrapDTO dto) {
        scrapService.applyScrap(dto);
        return Result.successMsg("报废申请提交成功");
    }

    /**
     * 审批报废申请
     * PUT /api/asset/scrap/approve
     *
     * 前端传入：scrapId（必填）、status（1=通过 2=驳回）、approveRemark
     */
    @PutMapping("/approve")
    @PreAuthorize("hasAuthority('asset:scrap:approve')")
    @Log(title = "报废审批", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> approve(@RequestBody AssetScrapDTO dto) {
        scrapService.approveScrap(dto);
        return Result.successMsg("审批完成");
    }

    /**
     * 执行报废
     * PUT /api/asset/scrap/execute/{scrapId}
     *
     * 审批通过后执行，将资产状态变更为"已报废"。
     * 报废后资产不再参与折旧计算和借用调拨。
     */
    @PutMapping("/execute/{scrapId}")
    @PreAuthorize("hasAuthority('asset:scrap:execute')")
    @Log(title = "执行报废", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> execute(@PathVariable Long scrapId) {
        scrapService.executeScrap(scrapId);
        return Result.successMsg("报废执行成功");
    }
}
