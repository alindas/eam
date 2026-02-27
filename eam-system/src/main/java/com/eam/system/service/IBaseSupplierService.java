package com.eam.system.service;

import com.eam.common.core.PageResult;
import com.eam.system.domain.BaseSupplier;
import com.eam.system.dto.SupplierDTO;

import java.util.List;

/**
 * 供应商管理 Service 接口
 *
 * 【接口命名规范回顾】
 * 接口名以 I 开头，表示 Interface。
 * 例如 IBaseSupplierService → 实现类 BaseSupplierServiceImpl。
 * 这是 Java 开发中非常常见的命名约定。
 */
public interface IBaseSupplierService {

    /**
     * 分页查询供应商列表
     *
     * @param dto 查询条件（包含分页参数）
     * @return 分页结果
     */
    PageResult<BaseSupplier> selectSupplierPage(SupplierDTO dto);

    /**
     * 根据ID查询供应商详情
     *
     * @param supplierId 供应商ID
     * @return 供应商信息
     */
    BaseSupplier selectSupplierById(Long supplierId);

    /**
     * 新增供应商
     *
     * @param dto 供应商信息
     */
    void addSupplier(SupplierDTO dto);

    /**
     * 修改供应商
     *
     * @param dto 供应商信息
     */
    void updateSupplier(SupplierDTO dto);

    /**
     * 删除供应商
     *
     * @param supplierId 供应商ID
     */
    void deleteSupplier(Long supplierId);

    /**
     * 批量删除供应商
     *
     * @param supplierIds ID列表
     */
    void deleteSupplierByIds(List<Long> supplierIds);
}
