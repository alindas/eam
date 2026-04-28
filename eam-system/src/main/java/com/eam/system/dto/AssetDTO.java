package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 资产信息DTO（数据传输对象）
 *
 * 【DTO的双重用途】
 * 1. 新增/修改资产时：作为请求体接收前端传来的数据（此时用 @Valid 校验）
 * 2. 查询资产列表时：作为查询条件（继承PageQuery获得分页参数）
 *
 * 注意看哪些字段加了 @NotBlank/@NotNull：
 * - 新增时必填的字段才需要校验注解
 * - 查询时所有条件都是可选的（不传就不过滤）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AssetDTO extends PageQuery {

    /** 资产ID（修改时必传，新增时不传） */
    private Long assetId;

    /** 资产编码（新增时必填） */
    @NotBlank(message = "资产编码不能为空")
    private String assetCode;

    /** 资产名称（新增时必填） */
    @NotBlank(message = "资产名称不能为空")
    private String assetName;

    /** 资产类别 */
    private String assetCategory;

    /** 资产状态 */
    private String assetStatus;

    /** 型号 */
    private String model;

    /** 规格 */
    private String specification;

    /** 品牌 */
    private String brand;

    /** 生产厂家 */
    private String manufacturer;

    /** 出厂编号 */
    private String serialNumber;

    /** 出厂日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate productionDate;

    /** 图片URL */
    private String imageUrl;

    // ===== 技术参数 =====
    private String power;
    private String voltage;
    private String rotationSpeed;
    private String weight;
    private String extraParams;

    // ===== 财务信息 =====
    private BigDecimal originalValue;
    private String depreciationMethod;
    private Integer usefulLife;
    private BigDecimal residualRate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate purchaseDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startUseDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate warrantyEndDate;

    // ===== 位置信息 =====
    private Long deptId;
    private String locationDesc;
    private Long custodianId;

    // ===== 关联信息 =====
    private Long supplierId;
    private String contractNo;
    private String attachmentUrls;

    private String remark;
}
