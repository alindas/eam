package com.eam.system.service;

import com.eam.common.core.PageResult;
import com.eam.system.domain.BaseSparePart;
import com.eam.system.dto.SparePartDTO;

import java.util.List;

/**
 * 备件管理 Service 接口
 *
 * 【备件管理的核心功能】
 * 除了基础的增删改查，还包括：
 * 1. 入库操作：备件采购到货后入库，增加库存
 * 2. 出库操作：维修领用时出库，减少库存
 * 3. 库存预警：检查并返回低库存备件列表
 */
public interface IBaseSparePartService {

    /**
     * 分页查询备件列表
     *
     * @param dto 查询条件
     * @return 分页结果
     */
    PageResult<BaseSparePart> selectSparePartPage(SparePartDTO dto);

    /**
     * 根据ID查询备件详情
     *
     * @param partId 备件ID
     * @return 备件信息
     */
    BaseSparePart selectSparePartById(Long partId);

    /**
     * 新增备件
     *
     * @param dto 备件信息
     */
    void addSparePart(SparePartDTO dto);

    /**
     * 修改备件
     *
     * @param dto 备件信息
     */
    void updateSparePart(SparePartDTO dto);

    /**
     * 删除备件
     *
     * @param partId 备件ID
     */
    void deleteSparePart(Long partId);

    /**
     * 批量删除备件
     *
     * @param partIds ID列表
     */
    void deleteSparePartByIds(List<Long> partIds);

    /**
     * 备件入库
     *
     * @param partId   备件ID
     * @param quantity 入库数量
     */
    void stockIn(Long partId, Integer quantity);

    /**
     * 备件出库
     *
     * @param partId   备件ID
     * @param quantity 出库数量
     */
    void stockOut(Long partId, Integer quantity);

    /**
     * 查询库存不足的备件（用于预警）
     *
     * @return 低库存备件列表
     */
    List<BaseSparePart> selectLowStockParts();
}
