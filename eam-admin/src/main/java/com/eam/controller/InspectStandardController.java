package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.InspectItem;
import com.eam.system.domain.InspectStandard;
import com.eam.system.dto.InspectStandardDTO;
import com.eam.system.service.IInspectStandardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 点检标准管理控制器
 *
 * 【点检标准管理包含两部分】
 * 1. 标准CRUD：/inspect/standard/**
 * 2. 标准下的检查项CRUD：/inspect/standard/item/**
 *
 * 为什么把检查项放在标准Controller下？
 * 因为检查项必须依附于标准存在（离开标准单独管理没有意义），
 * 在业务上它们是"聚合关系"。
 */
@RestController
@RequestMapping("/inspect/standard")
@RequiredArgsConstructor
public class InspectStandardController {

    private final IInspectStandardService standardService;

    // ===== 标准管理 =====

    /** 分页查询标准列表 */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('inspect:standard:list')")
    public Result<PageResult<InspectStandard>> list(InspectStandardDTO dto) {
        return Result.success(standardService.selectStandardPage(dto));
    }

    /** 查询标准详情 */
    @GetMapping("/{standardId}")
    @PreAuthorize("hasAuthority('inspect:standard:query')")
    public Result<InspectStandard> getById(@PathVariable Long standardId) {
        return Result.success(standardService.selectStandardById(standardId));
    }

    /** 新增标准 */
    @PostMapping
    @PreAuthorize("hasAuthority('inspect:standard:add')")
    @Log(title = "点检标准", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@Valid @RequestBody InspectStandardDTO dto) {
        standardService.addStandard(dto);
        return Result.successMsg("新增点检标准成功");
    }

    /** 修改标准 */
    @PutMapping
    @PreAuthorize("hasAuthority('inspect:standard:edit')")
    @Log(title = "点检标准", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@Valid @RequestBody InspectStandardDTO dto) {
        standardService.updateStandard(dto);
        return Result.successMsg("修改点检标准成功");
    }

    /** 删除标准 */
    @DeleteMapping("/{standardId}")
    @PreAuthorize("hasAuthority('inspect:standard:remove')")
    @Log(title = "点检标准", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long standardId) {
        standardService.deleteStandard(standardId);
        return Result.successMsg("删除成功");
    }

    // ===== 检查项管理 =====

    /**
     * 查询标准下的所有检查项
     * GET /api/inspect/standard/{standardId}/items
     *
     * 这里使用RESTful嵌套资源的写法：
     * /standard/{standardId}/items 表示"某个标准下的所有检查项"
     */
    @GetMapping("/{standardId}/items")
    @PreAuthorize("hasAuthority('inspect:standard:query')")
    public Result<List<InspectItem>> listItems(@PathVariable Long standardId) {
        return Result.success(standardService.selectItemsByStandardId(standardId));
    }

    /** 新增检查项 */
    @PostMapping("/item")
    @PreAuthorize("hasAuthority('inspect:standard:add')")
    @Log(title = "点检项目", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> addItem(@RequestBody InspectItem item) {
        standardService.addItem(item);
        return Result.successMsg("新增检查项成功");
    }

    /** 修改检查项 */
    @PutMapping("/item")
    @PreAuthorize("hasAuthority('inspect:standard:edit')")
    @Log(title = "点检项目", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> editItem(@RequestBody InspectItem item) {
        standardService.updateItem(item);
        return Result.successMsg("修改检查项成功");
    }

    /** 删除检查项 */
    @DeleteMapping("/item/{itemId}")
    @PreAuthorize("hasAuthority('inspect:standard:remove')")
    @Log(title = "点检项目", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> removeItem(@PathVariable Long itemId) {
        standardService.deleteItem(itemId);
        return Result.successMsg("删除检查项成功");
    }
}
