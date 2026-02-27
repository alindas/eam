package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 备件/配件实体类 - 对应数据库中的 base_spare_part 表
 *
 * 【备件管理的意义】
 * 设备维修需要使用备件/配件，良好的备件管理可以：
 * 1. 确保常用备件有充足库存，避免"等件停机"
 * 2. 设置最低库存预警，及时补充
 * 3. 追踪备件使用去向，控制维修成本
 * 4. 记录备件与设备的对应关系，快速查找适用备件
 *
 * 【库存预警逻辑】
 * 当 stockQuantity < minStock 时，系统应自动生成"库存不足预警"通知
 * 这个逻辑在 AlertService 中实现
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_spare_part")
public class BaseSparePart extends BaseEntity {

    /** 备件ID（主键，自增） */
    @TableId(value = "part_id", type = IdType.AUTO)
    private Long partId;

    /** 备件编码（唯一，如 SP-0001） */
    private String partCode;

    /** 备件名称 */
    private String partName;

    /** 备件分类（关联字典 spare_part_category） */
    private String partCategory;

    /** 型号规格 */
    private String model;

    /** 计量单位（个、台、根、桶等） */
    private String unit;

    /**
     * 单价
     *
     * 【BigDecimal 用于金额的原因】
     * 金额计算必须使用 BigDecimal，避免 double 的精度丢失问题。
     * 例如：double 下 0.1 + 0.2 = 0.30000000000000004
     */
    private BigDecimal unitPrice;

    /** 库存数量 */
    private Integer stockQuantity;

    /**
     * 最低库存（安全库存量）
     * 当实际库存 < 最低库存时，系统自动发送预警通知
     */
    private Integer minStock;

    /** 最高库存（防止过度采购） */
    private Integer maxStock;

    /** 存放位置ID（关联 base_location） */
    private Long locationId;

    /** 供应商ID（关联 base_supplier） */
    private Long supplierId;

    /** 供应商名称（冗余字段） */
    private String supplierName;

    /** 适用资产类型说明 */
    private String applicableAsset;

    /** 状态（0正常 1停用） */
    private String status;
}
