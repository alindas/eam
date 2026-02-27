package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.Result;
import com.eam.system.domain.BaseLocation;
import com.eam.system.dto.LocationDTO;
import com.eam.system.service.IBaseLocationService;
import com.eam.system.vo.LocationTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 位置管理控制器
 *
 * 【树形数据的API设计】
 * 位置管理提供两种查询方式：
 * 1. /tree  → 返回树形结构（用于前端树形组件展示）
 * 2. /list  → 返回平铺列表（用于搜索/筛选场景）
 *
 * 【API路径】
 * /api/basedata/location/xxx
 */
@RestController
@RequestMapping("/basedata/location")
@RequiredArgsConstructor
public class LocationController {

    private final IBaseLocationService locationService;

    /**
     * 查询位置树形结构
     * GET /api/basedata/location/tree
     *
     * 【树形数据的用途】
     * 前端使用 el-tree 或类似的树形组件渲染，
     * 用户可以展开/折叠查看层级关系。
     */
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('basedata:location:list')")
    public Result<List<LocationTreeVO>> tree() {
        List<LocationTreeVO> treeData = locationService.selectLocationTree();
        return Result.success(treeData);
    }

    /**
     * 查询位置列表（平铺）
     * GET /api/basedata/location/list
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('basedata:location:list')")
    public Result<List<BaseLocation>> list(LocationDTO dto) {
        List<BaseLocation> list = locationService.selectLocationList(dto);
        return Result.success(list);
    }

    /**
     * 查询位置详情
     * GET /api/basedata/location/{locationId}
     */
    @GetMapping("/{locationId}")
    @PreAuthorize("hasAuthority('basedata:location:query')")
    public Result<BaseLocation> getById(@PathVariable Long locationId) {
        BaseLocation location = locationService.selectLocationById(locationId);
        return Result.success(location);
    }

    /**
     * 新增位置
     * POST /api/basedata/location
     */
    @PostMapping
    @PreAuthorize("hasAuthority('basedata:location:add')")
    @Log(title = "位置管理", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> add(@RequestBody LocationDTO dto) {
        locationService.addLocation(dto);
        return Result.successMsg("新增位置成功");
    }

    /**
     * 修改位置
     * PUT /api/basedata/location
     */
    @PutMapping
    @PreAuthorize("hasAuthority('basedata:location:edit')")
    @Log(title = "位置管理", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> edit(@RequestBody LocationDTO dto) {
        locationService.updateLocation(dto);
        return Result.successMsg("修改位置成功");
    }

    /**
     * 删除位置
     * DELETE /api/basedata/location/{locationId}
     *
     * 注意：如果该位置下有子位置，不允许直接删除（需先删除子位置）。
     */
    @DeleteMapping("/{locationId}")
    @PreAuthorize("hasAuthority('basedata:location:remove')")
    @Log(title = "位置管理", businessType = Constants.BUSINESS_TYPE_DELETE)
    public Result<Void> remove(@PathVariable Long locationId) {
        locationService.deleteLocation(locationId);
        return Result.successMsg("删除位置成功");
    }
}
