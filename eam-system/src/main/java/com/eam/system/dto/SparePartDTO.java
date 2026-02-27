package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 备件管理查询/新增/修改 DTO
 *
 * 【备件管理的核心操作】
 * 1. 基础的增删改查
 * 2. 入库操作：增加库存数量（stockQuantity += 入库量）
 * 3. 出库操作：减少库存数量（stockQuantity -= 出库量），用于维修领用
 * 4. 库存预警：当 stockQuantity < minStock 时触发预警
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SparePartDTO extends PageQuery {

    /** 备件ID（修改时传入） */
    private Long partId;

    /** 备件编码 */
    private String partCode;

    /** 备件名称（查询时模糊搜索） */
    private String partName;

    /** 备件分类（查询条件） */
    private String partCategory;

    /** 型号规格 */
    private String model;

    /** 计量单位 */
    private String unit;

    /** 单价 */
    private BigDecimal unitPrice;

    /** 库存数量 */
    private Integer stockQuantity;

    /** 最低库存 */
    private Integer minStock;

    /** 最高库存 */
    private Integer maxStock;

    /** 存放位置ID */
    private Long locationId;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 适用资产类型 */
    private String applicableAsset;

    /** 状态 */
    private String status;

    /** 备注 */
    private String remark;

    /**
     * 入库/出库数量
     *
     * 【用途说明】
     * 这个字段不对应数据库表中的任何列，仅用于入库和出库接口。
     * 入库时：stockQuantity += quantity
     * 出库时：stockQuantity -= quantity
     */
    private Integer quantity;
}
