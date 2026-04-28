package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.AssetInfo;
import com.eam.system.dto.AssetDTO;
import com.eam.system.vo.AssetVO;

import java.util.List;

/**
 * 资产信息 Service接口
 *
 * 【IService<T>接口】
 * MyBatis Plus提供的通用Service接口，定义了常用的增删改查方法。
 * 继承它可以自动获得save、remove、update、get、list等方法。
 *
 * 本接口中定义的是业务层面的自定义方法，
 * 通用的CRUD方法由IService提供。
 */
public interface IAssetInfoService extends IService<AssetInfo> {

    /**
     * 分页查询资产列表
     *
     * @param assetDTO 查询条件（包含分页参数）
     * @return 分页结果
     */
    PageResult<AssetVO> selectAssetPage(AssetDTO assetDTO);

    /**
     * 根据ID查询资产详情
     *
     * @param assetId 资产ID
     * @return 资产VO（包含翻译字段）
     */
    AssetVO selectAssetById(Long assetId);

    /**
     * 新增资产
     *
     * @param assetDTO 资产数据
     */
    void addAsset(AssetDTO assetDTO);

    /**
     * 修改资产
     *
     * @param assetDTO 资产数据
     */
    void updateAsset(AssetDTO assetDTO);

    /**
     * 删除资产（逻辑删除）
     *
     * @param assetId 资产ID
     */
    void deleteAsset(Long assetId);

    /**
     * 批量删除资产
     *
     * @param assetIds 资产ID数组
     */
    void deleteAssetByIds(List<Long> assetIds);

    /**
     * 计算资产折旧（指定年月）
     * 通常由定时任务按月调用
     *
     * @param year  年份
     * @param month 月份
     */
    void calculateDepreciation(int year, int month);
}
