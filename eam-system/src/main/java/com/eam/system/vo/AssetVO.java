package com.eam.system.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 资产信息VO（视图对象）
 *
 * 【VO的作用】
 * 将资产信息返回给前端时，除了数据库中的字段，
 * 还需要一些关联查询的展示字段，如：
 * - 部门名称（数据库中只存了dept_id）
 * - 保管人姓名（数据库中只存了custodian_id）
 * - 资产类别名称（数据库中只存了类别编码）
 *
 * 这些"翻译"后的字段放在VO中，domain实体类保持和数据库一致。
 */
@Data
public class AssetVO {

    private Long assetId;
    private String assetCode;
    private String assetName;
    private String assetCategory;
    /** 资产类别名称（翻译字段，如"设备类"） */
    private String assetCategoryName;
    private String assetStatus;
    /** 资产状态名称（翻译字段，如"在用"） */
    private String assetStatusName;
    private String model;
    private String specification;
    private String brand;
    private String manufacturer;
    private String serialNumber;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate productionDate;
    private String imageUrl;

    // 技术参数
    private String power;
    private String voltage;
    private String rotationSpeed;
    private String weight;
    private String extraParams;

    // 财务信息
    private BigDecimal originalValue;
    private BigDecimal currentValue;
    private BigDecimal accumulatedDepreciation;
    private String depreciationMethod;
    /** 折旧方法名称（翻译字段） */
    private String depreciationMethodName;
    private Integer usefulLife;
    private BigDecimal residualRate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate purchaseDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startUseDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate warrantyEndDate;

    /**
     * 资产成新率（%）
     * 成新率 = 当前净值 ÷ 原值 × 100%
     * 反映资产还有多少"新"的价值
     */
    private BigDecimal newRate;

    /**
     * 已使用年限
     * 从启用日期到现在的年数
     */
    private Integer usedYears;

    /**
     * 是否超期服役
     * 已使用年限 > 预计使用年限
     */
    private Boolean overdue;

    /**
     * 质保是否即将到期（30天内）
     */
    private Boolean warrantyExpiring;

    // 位置信息
    private Long deptId;
    /** 部门名称（翻译字段） */
    private String deptName;
    private String locationDesc;
    private Long custodianId;
    /** 保管人姓名（翻译字段） */
    private String custodianName;

    // 关联信息
    private Long supplierId;
    /** 供应商名称（翻译字段） */
    private String supplierName;
    private String contractNo;
    private String attachmentUrls;
    private String qrCode;

    // 公共字段
    private String remark;
    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    private String updateBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
