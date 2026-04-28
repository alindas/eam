package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 资产信息实体类 - 对应数据库中的 asset_info 表
 *
 * 【资产台账的核心表】
 * 记录每一项资产的详细信息，是整个EAM系统的核心数据。
 * 一条记录代表一个资产，包含该资产的基本信息、技术参数、财务信息和位置信息。
 *
 * 【BigDecimal类型说明】
 * 金额字段使用BigDecimal而非double/float，因为：
 * - double/float有精度丢失问题（0.1 + 0.2 ≠ 0.3）
 * - BigDecimal能精确表示任意精度的小数
 * - 在财务计算中，精度丢失是不可接受的
 *
 * 【LocalDate vs LocalDateTime】
 * - LocalDate：只有日期，如2024-01-15（用于购入日期、质保日期等）
 * - LocalDateTime：日期+时间，如2024-01-15 10:30:00（用于创建时间、操作时间等）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_info")
public class AssetInfo extends BaseEntity {

    /** 资产ID（主键，数据库自增） */
    @TableId(value = "asset_id", type = IdType.AUTO)
    private Long assetId;

    // ===== 基本信息 =====

    /** 资产编码（唯一，如 EQ-2024-0001） */
    private String assetCode;

    /** 资产名称 */
    private String assetName;

    /** 资产类别（关联字典 asset_category） */
    private String assetCategory;

    /** 资产状态（关联字典 asset_status：1在用 2闲置 3维修中 4已报废） */
    private String assetStatus;

    /** 型号 */
    private String model;

    /** 规格 */
    private String specification;

    /** 品牌 */
    private String brand;

    /** 生产厂家 */
    private String manufacturer;

    /** 出厂编号/序列号 */
    private String serialNumber;

    /** 出厂日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate productionDate;

    /** 资产图片URL */
    private String imageUrl;

    // ===== 技术参数 =====

    /** 功率（如：5.5kW） */
    private String power;

    /** 电压（如：380V） */
    private String voltage;

    /** 转速（如：1450r/min） */
    private String rotationSpeed;

    /** 重量（如：500kg） */
    private String weight;

    /** 扩展技术参数（JSON格式） */
    private String extraParams;

    // ===== 财务信息 =====

    /** 资产原值（购入价格） */
    private BigDecimal originalValue;

    /** 当前净值（原值-累计折旧） */
    private BigDecimal currentValue;

    /** 累计折旧金额 */
    private BigDecimal accumulatedDepreciation;

    /**
     * 折旧方法
     * - straight：直线法（每年折旧金额相同）
     * - double_declining：双倍余额递减法（前期折旧多，后期少）
     */
    private String depreciationMethod;

    /** 预计使用年限 */
    private Integer usefulLife;

    /** 预计残值率（%） */
    private BigDecimal residualRate;

    /** 购入日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate purchaseDate;

    /** 启用日期（开始计算折旧） */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startUseDate;

    /** 质保到期日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate warrantyEndDate;

    // ===== 位置信息 =====

    /** 所属部门ID */
    private Long deptId;

    /** 位置ID（第五阶段扩展） */
    private Long locationId;

    /** 具体位置描述 */
    private String locationDesc;

    /** 保管人ID（员工ID） */
    private Long custodianId;

    // ===== 关联信息 =====

    /** 供应商ID（第五阶段扩展） */
    private Long supplierId;

    /** 合同编号 */
    private String contractNo;

    /** 附件URL列表（JSON数组） */
    private String attachmentUrls;

    /** 二维码图片URL */
    private String qrCode;
}
