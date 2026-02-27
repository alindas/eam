package com.eam.system.service;

import com.eam.system.domain.BaseLocation;
import com.eam.system.dto.LocationDTO;
import com.eam.system.vo.LocationTreeVO;

import java.util.List;

/**
 * 位置管理 Service 接口
 *
 * 【树形数据的接口设计】
 * 位置管理不使用分页查询，而是返回树形结构数据。
 * 前端通常一次性加载所有位置数据（因为位置数量通常不会太多），
 * 然后用树形组件展示。
 *
 * 如果数据量很大（上千个位置），可以改为"懒加载"模式：
 * 先加载顶级节点，点击展开时再加载子节点。
 */
public interface IBaseLocationService {

    /**
     * 查询位置树形结构
     *
     * @return 树形位置列表（嵌套结构）
     */
    List<LocationTreeVO> selectLocationTree();

    /**
     * 查询位置列表（平铺，不分页）
     *
     * @param dto 查询条件
     * @return 位置列表
     */
    List<BaseLocation> selectLocationList(LocationDTO dto);

    /**
     * 根据ID查询位置详情
     *
     * @param locationId 位置ID
     * @return 位置信息
     */
    BaseLocation selectLocationById(Long locationId);

    /**
     * 新增位置
     *
     * @param dto 位置信息
     */
    void addLocation(LocationDTO dto);

    /**
     * 修改位置
     *
     * @param dto 位置信息
     */
    void updateLocation(LocationDTO dto);

    /**
     * 删除位置
     *
     * @param locationId 位置ID
     */
    void deleteLocation(Long locationId);
}
