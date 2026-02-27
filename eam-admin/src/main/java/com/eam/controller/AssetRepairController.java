package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.AssetRepair;
import com.eam.system.dto.AssetRepairDTO;
import com.eam.system.service.IAssetRepairService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 资产维修控制器
 *
 * 【维修流程对应的API】
 *   报修       → POST   /asset/repair          （创建维修单）
 *   指派/更新  → PUT    /asset/repair           （分派维修人员）
 *   完成维修   → PUT    /asset/repair/complete/{repairId}
 *   验收       → PUT    /asset/repair/accept/{repairId}
 *   列表       → GET    /asset/repair/list
 *
 * 【维修与资产状态的联动】
 * 报修时：资产状态 → 维修中（3）
 * 验收后：资产状态 → 在用（1）
 */
@RestController
@RequestMapping("/asset/repair")
@RequiredArgsConstructor
public class AssetRepairController {

    private final IAssetRepairService repairService;

    /**
     * 查询维修记录列表
     * GET /api/asset/repair/list
     *
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @param status   状态筛选（0待维修 1维修中 2已完成 3已验收）
     * @param assetId  资产ID筛选（查看某台设备的维修历史）
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('asset:repair:list')")
    public Result<PageResult<AssetRepair>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long assetId) {
        PageResult<AssetRepair> pageResult = repairService.selectRepairPage(pageNum, pageSize, status, assetId);
        return Result.success(pageResult);
    }

    /**
     * 提交维修报修
     * POST /api/asset/repair
     *
     * 前端传入：assetId（必填）、faultDescription、faultLevel
     * 系统自动：生成维修单号、设置资产状态为维修中
     */
    @PostMapping
    @PreAuthorize("hasAuthority('asset:repair:add')")
    @Log(title = "资产报修", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@Valid @RequestBody AssetRepairDTO dto) {
        repairService.addRepair(dto);
        return Result.successMsg("报修成功");
    }

    /**
     * 更新维修信息（指派维修人员、填写维修内容）
     * PUT /api/asset/repair
     *
     * 前端传入：repairId（必填）、repairUserId、repairContent、repairCost等
     */
    @PutMapping
    @PreAuthorize("hasAuthority('asset:repair:edit')")
    @Log(title = "维修管理", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> update(@RequestBody AssetRepairDTO dto) {
        repairService.updateRepair(dto);
        return Result.successMsg("更新成功");
    }

    /**
     * 标记维修完成
     * PUT /api/asset/repair/complete/{repairId}
     *
     * 维修人员完成维修后调用，可附带维修内容和费用信息。
     */
    @PutMapping("/complete/{repairId}")
    @PreAuthorize("hasAuthority('asset:repair:complete')")
    @Log(title = "维修完成", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> complete(@PathVariable Long repairId, @RequestBody(required = false) AssetRepairDTO dto) {
        repairService.completeRepair(repairId, dto);
        return Result.successMsg("维修完成");
    }

    /**
     * 验收维修结果
     * PUT /api/asset/repair/accept/{repairId}
     *
     * 验收通过后，资产状态自动恢复为"在用"。
     */
    @PutMapping("/accept/{repairId}")
    @PreAuthorize("hasAuthority('asset:repair:accept')")
    @Log(title = "维修验收", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> accept(@PathVariable Long repairId, @RequestBody(required = false) AssetRepairDTO dto) {
        repairService.acceptRepair(repairId, dto);
        return Result.successMsg("验收通过，资产已恢复在用");
    }
}
