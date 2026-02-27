package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.dto.AssetDTO;
import com.eam.system.service.IAssetInfoService;
import com.eam.system.vo.AssetVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 资产台账控制器
 *
 * 【资产台账是什么？】
 * 资产台账是企业对所有固定资产进行登记、管理的基础记录表。
 * 每台设备都有一条台账记录，包含基本信息、技术参数、财务信息等。
 *
 * 【API路径说明】
 * 完整路径 = context-path + controller路径 + 方法路径
 * 例如: /api/asset/info/list（context-path配置为/api）
 *
 * 【权限标识格式】
 * 模块:功能:操作 → asset:info:list 表示资产模块-台账功能-查询操作
 */
@RestController
@RequestMapping("/asset/info")
@RequiredArgsConstructor
public class AssetController {

    private final IAssetInfoService assetInfoService;

    /**
     * 分页查询资产列表
     * GET /api/asset/info/list
     *
     * AssetDTO继承了PageQuery，包含分页参数和查询条件。
     * 前端可传参：pageNum, pageSize, assetCode, assetName, assetCategory, assetStatus, deptId
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('asset:info:list')")
    public Result<PageResult<AssetVO>> list(AssetDTO assetDTO) {
        PageResult<AssetVO> pageResult = assetInfoService.selectAssetPage(assetDTO);
        return Result.success(pageResult);
    }

    /**
     * 查询资产详情
     * GET /api/asset/info/{assetId}
     */
    @GetMapping("/{assetId}")
    @PreAuthorize("hasAuthority('asset:info:query')")
    public Result<AssetVO> getById(@PathVariable Long assetId) {
        AssetVO assetVO = assetInfoService.selectAssetById(assetId);
        return Result.success(assetVO);
    }

    /**
     * 新增资产
     * POST /api/asset/info
     *
     * 【@Valid 注解的作用】
     * 会触发 AssetDTO 中 @NotBlank 等校验注解。
     * 如果校验不通过，会被全局异常处理器捕获并返回错误信息。
     */
    @PostMapping
    @PreAuthorize("hasAuthority('asset:info:add')")
    @Log(title = "资产台账", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@Valid @RequestBody AssetDTO assetDTO) {
        assetInfoService.addAsset(assetDTO);
        return Result.successMsg("新增资产成功");
    }

    /**
     * 修改资产
     * PUT /api/asset/info
     */
    @PutMapping
    @PreAuthorize("hasAuthority('asset:info:edit')")
    @Log(title = "资产台账", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@Valid @RequestBody AssetDTO assetDTO) {
        assetInfoService.updateAsset(assetDTO);
        return Result.successMsg("修改资产成功");
    }

    /**
     * 删除资产
     * DELETE /api/asset/info/{assetId}
     */
    @DeleteMapping("/{assetId}")
    @PreAuthorize("hasAuthority('asset:info:remove')")
    @Log(title = "资产台账", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long assetId) {
        assetInfoService.deleteAsset(assetId);
        return Result.successMsg("删除资产成功");
    }

    /**
     * 批量删除资产
     * DELETE /api/asset/info/batch/{assetIds}
     *
     * 【批量删除的URL约定】
     * /batch/1,2,3 → assetIds = "1,2,3"
     * 需要手动解析为Long列表
     */
    @DeleteMapping("/batch/{assetIds}")
    @PreAuthorize("hasAuthority('asset:info:remove')")
    @Log(title = "资产台账", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> batchRemove(@PathVariable String assetIds) {
        // 将逗号分隔的ID字符串转为Long列表
        List<Long> idList = Arrays.stream(assetIds.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        assetInfoService.deleteAssetByIds(idList);
        return Result.successMsg("批量删除成功");
    }

    /**
     * 执行资产折旧计算
     * POST /api/asset/info/depreciation
     *
     * 【折旧计算触发方式】
     * 通常由定时任务每月自动触发，也可以由管理员手动触发。
     * 传入年份和月份，计算该月所有在用资产的折旧额。
     */
    @PostMapping("/depreciation")
    @PreAuthorize("hasAuthority('asset:info:depreciation')")
    @Log(title = "折旧计算", businessType = Constants.BUSINESS_TYPE_OTHER)
    public Result<Void> calculateDepreciation(@RequestParam int year, @RequestParam int month) {
        assetInfoService.calculateDepreciation(year, month);
        return Result.successMsg(year + "-" + month + "月折旧计算完成");
    }
}
