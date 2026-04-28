package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.BaseSparePart;
import com.eam.system.dto.SparePartDTO;
import com.eam.system.service.IBaseSparePartService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 备件管理控制器
 *
 * 【备件管理的特殊接口】
 * 除了标准的 CRUD 接口，还提供：
 * - 入库接口 POST /stock-in     → 增加库存
 * - 出库接口 POST /stock-out    → 减少库存
 * - 低库存查询 GET /low-stock   → 预警用
 *
 * 【API路径】
 * /api/basedata/sparepart/xxx
 */
@RestController
@RequestMapping("/basedata/sparepart")
@RequiredArgsConstructor
public class SparePartController {

    private final IBaseSparePartService sparePartService;

    /**
     * 分页查询备件列表
     * GET /api/basedata/sparepart/list
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('basedata:sparepart:list')")
    public Result<PageResult<BaseSparePart>> list(SparePartDTO dto) {
        PageResult<BaseSparePart> pageResult = sparePartService.selectSparePartPage(dto);
        return Result.success(pageResult);
    }

    /**
     * 查询备件详情
     * GET /api/basedata/sparepart/{partId}
     */
    @GetMapping("/{partId}")
    @PreAuthorize("hasAuthority('basedata:sparepart:query')")
    public Result<BaseSparePart> getById(@PathVariable Long partId) {
        BaseSparePart sparePart = sparePartService.selectSparePartById(partId);
        return Result.success(sparePart);
    }

    /**
     * 新增备件
     * POST /api/basedata/sparepart
     */
    @PostMapping
    @PreAuthorize("hasAuthority('basedata:sparepart:add')")
    @Log(title = "备件管理", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@RequestBody SparePartDTO dto) {
        sparePartService.addSparePart(dto);
        return Result.successMsg("新增备件成功");
    }

    /**
     * 修改备件
     * PUT /api/basedata/sparepart
     */
    @PutMapping
    @PreAuthorize("hasAuthority('basedata:sparepart:edit')")
    @Log(title = "备件管理", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@RequestBody SparePartDTO dto) {
        sparePartService.updateSparePart(dto);
        return Result.successMsg("修改备件成功");
    }

    /**
     * 删除备件
     * DELETE /api/basedata/sparepart/{partId}
     */
    @DeleteMapping("/{partId}")
    @PreAuthorize("hasAuthority('basedata:sparepart:remove')")
    @Log(title = "备件管理", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long partId) {
        sparePartService.deleteSparePart(partId);
        return Result.successMsg("删除备件成功");
    }

    /**
     * 批量删除备件
     * DELETE /api/basedata/sparepart/batch/{partIds}
     */
    @DeleteMapping("/batch/{partIds}")
    @PreAuthorize("hasAuthority('basedata:sparepart:remove')")
    @Log(title = "备件管理", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> batchRemove(@PathVariable String partIds) {
        List<Long> idList = Arrays.stream(partIds.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        sparePartService.deleteSparePartByIds(idList);
        return Result.successMsg("批量删除成功");
    }

    /**
     * 备件入库
     * POST /api/basedata/sparepart/stock-in
     *
     * 【入库操作】
     * 前端传入 partId（备件ID）和 quantity（入库数量）。
     * 系统会自动增加该备件的库存数量。
     *
     * @param partId   备件ID
     * @param quantity 入库数量（必须大于0）
     */
    @PostMapping("/stock-in")
    @PreAuthorize("hasAuthority('basedata:sparepart:edit')")
    @Log(title = "备件入库", businessType = Constants.BUSINESS_TYPE_OTHER)
    public Result<Void> stockIn(@RequestParam Long partId, @RequestParam Integer quantity) {
        sparePartService.stockIn(partId, quantity);
        return Result.successMsg("入库成功");
    }

    /**
     * 备件出库
     * POST /api/basedata/sparepart/stock-out
     *
     * 【出库操作】
     * 维修人员领用备件时使用。
     * 如果库存不足，会返回错误提示。
     */
    @PostMapping("/stock-out")
    @PreAuthorize("hasAuthority('basedata:sparepart:edit')")
    @Log(title = "备件出库", businessType = Constants.BUSINESS_TYPE_OTHER)
    public Result<Void> stockOut(@RequestParam Long partId, @RequestParam Integer quantity) {
        sparePartService.stockOut(partId, quantity);
        return Result.successMsg("出库成功");
    }

    /**
     * 查询低库存备件（预警列表）
     * GET /api/basedata/sparepart/low-stock
     *
     * 管理员可以查看哪些备件库存不足，需要及时补货。
     */
    @GetMapping("/low-stock")
    @PreAuthorize("hasAuthority('basedata:sparepart:list')")
    public Result<List<BaseSparePart>> lowStock() {
        List<BaseSparePart> lowStockParts = sparePartService.selectLowStockParts();
        return Result.success(lowStockParts);
    }
}
