package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.SysDictData;
import com.eam.system.domain.SysDictType;
import com.eam.system.dto.DictDataDTO;
import com.eam.system.dto.DictTypeDTO;
import com.eam.system.service.ISysDictService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典管理控制器
 *
 * 字典模块包含两部分：
 * 1. 字典类型（如：资产状态、资产分类）
 * 2. 字典数据（如：在用、闲置、报废）
 *
 * 前端下拉选择、状态标签等都依赖字典数据
 */
@RestController
@RequestMapping("/system/dict")
@RequiredArgsConstructor
public class SysDictController {

    private final ISysDictService dictService;

    // ============ 字典类型 ============

    /** 分页查询字典类型 */
    @GetMapping("/type/list")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result<PageResult<SysDictType>> typeList(DictTypeDTO dictTypeDTO) {
        PageResult<SysDictType> pageResult = dictService.selectDictTypePage(dictTypeDTO);
        return Result.success(pageResult);
    }

    /** 新增字典类型 */
    @PostMapping("/type")
    @PreAuthorize("hasAuthority('system:dict:add')")
    @Log(title = "字典类型", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> addType(@Valid @RequestBody DictTypeDTO dictTypeDTO) {
        SysDictType dictType = new SysDictType();
        dictType.setDictName(dictTypeDTO.getDictName());
        dictType.setDictType(dictTypeDTO.getDictType());
        dictType.setRemark(dictTypeDTO.getRemark());
        dictType.setStatus(dictTypeDTO.getStatus());
        dictService.addDictType(dictTypeDTO);
        return Result.successMsg("新增字典类型成功");
    }

    /** 修改字典类型 */
    @PutMapping("/type")
    @PreAuthorize("hasAuthority('system:dict:edit')")
    @Log(title = "字典类型", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> editType(@Valid @RequestBody DictTypeDTO dictTypeDTO) {
        dictService.updateDictType(dictTypeDTO);
        return Result.successMsg("修改字典类型成功");
    }

    /** 删除字典类型 */
    @DeleteMapping("/type/{dictId}")
    @PreAuthorize("hasAuthority('system:dict:remove')")
    @Log(title = "字典类型", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> removeType(@PathVariable Long dictId) {
        dictService.deleteDictType(dictId);
        return Result.successMsg("删除字典类型成功");
    }

    // ============ 字典数据 ============

    /**
     * 根据字典类型获取字典数据
     * GET /api/system/dict/data/type/{dictType}
     *
     * 前端常用：根据字典类型编码获取下拉选项
     * 例如：/data/type/asset_status → 返回在用、闲置、报废等
     */
    @GetMapping("/data/type/{dictType}")
    public Result<List<SysDictData>> dataByType(@PathVariable String dictType) {
        List<SysDictData> dataList = dictService.selectDictDataByType(dictType);
        return Result.success(dataList);
    }

    /** 新增字典数据 */
    @PostMapping("/data")
    @PreAuthorize("hasAuthority('system:dict:add')")
    @Log(title = "字典数据", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> addData(@Valid @RequestBody DictDataDTO dictDataDTO) {
        dictService.addDictData(dictDataDTO);
        return Result.successMsg("新增字典数据成功");
    }

    /** 修改字典数据 */
    @PutMapping("/data")
    @PreAuthorize("hasAuthority('system:dict:edit')")
    @Log(title = "字典数据", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> editData(@Valid @RequestBody DictDataDTO dictDataDTO) {
        dictService.updateDictData(dictDataDTO);
        return Result.successMsg("修改字典数据成功");
    }

    /** 删除字典数据 */
    @DeleteMapping("/data/{dictCode}")
    @PreAuthorize("hasAuthority('system:dict:remove')")
    @Log(title = "字典数据", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> removeData(@PathVariable Long dictCode) {
        dictService.deleteDictData(dictCode);
        return Result.successMsg("删除字典数据成功");
    }
}
