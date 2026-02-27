package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.BaseSupplier;
import com.eam.system.dto.SupplierDTO;
import com.eam.system.service.IBaseSupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 供应商管理控制器
 *
 * 【基础数据模块说明】
 * 供应商管理属于"基础数据"模块，为资产管理和维修管理提供基础支撑。
 * 在新增资产或采购备件时，需要选择供应商。
 *
 * 【API路径】
 * 完整路径 = /api/basedata/supplier/xxx
 */
@RestController
@RequestMapping("/basedata/supplier")
@RequiredArgsConstructor
public class SupplierController {

    private final IBaseSupplierService supplierService;

    /**
     * 分页查询供应商列表
     * GET /api/basedata/supplier/list
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('basedata:supplier:list')")
    public Result<PageResult<BaseSupplier>> list(SupplierDTO dto) {
        PageResult<BaseSupplier> pageResult = supplierService.selectSupplierPage(dto);
        return Result.success(pageResult);
    }

    /**
     * 查询供应商详情
     * GET /api/basedata/supplier/{supplierId}
     */
    @GetMapping("/{supplierId}")
    @PreAuthorize("hasAuthority('basedata:supplier:query')")
    public Result<BaseSupplier> getById(@PathVariable Long supplierId) {
        BaseSupplier supplier = supplierService.selectSupplierById(supplierId);
        return Result.success(supplier);
    }

    /**
     * 新增供应商
     * POST /api/basedata/supplier
     */
    @PostMapping
    @PreAuthorize("hasAuthority('basedata:supplier:add')")
    @Log(title = "供应商管理", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@RequestBody SupplierDTO dto) {
        supplierService.addSupplier(dto);
        return Result.successMsg("新增供应商成功");
    }

    /**
     * 修改供应商
     * PUT /api/basedata/supplier
     */
    @PutMapping
    @PreAuthorize("hasAuthority('basedata:supplier:edit')")
    @Log(title = "供应商管理", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@RequestBody SupplierDTO dto) {
        supplierService.updateSupplier(dto);
        return Result.successMsg("修改供应商成功");
    }

    /**
     * 删除供应商
     * DELETE /api/basedata/supplier/{supplierId}
     */
    @DeleteMapping("/{supplierId}")
    @PreAuthorize("hasAuthority('basedata:supplier:remove')")
    @Log(title = "供应商管理", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long supplierId) {
        supplierService.deleteSupplier(supplierId);
        return Result.successMsg("删除供应商成功");
    }

    /**
     * 批量删除供应商
     * DELETE /api/basedata/supplier/batch/{supplierIds}
     */
    @DeleteMapping("/batch/{supplierIds}")
    @PreAuthorize("hasAuthority('basedata:supplier:remove')")
    @Log(title = "供应商管理", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> batchRemove(@PathVariable String supplierIds) {
        List<Long> idList = Arrays.stream(supplierIds.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        supplierService.deleteSupplierByIds(idList);
        return Result.successMsg("批量删除成功");
    }
}
