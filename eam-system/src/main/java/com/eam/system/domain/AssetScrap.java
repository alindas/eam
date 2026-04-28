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
import java.time.LocalDateTime;

/**
 * 资产报废记录实体类 - 对应数据库中的 asset_scrap 表
 *
 * 【资产报废场景】
 * 当一项资产达到使用年限、严重损坏或技术淘汰时，
 * 需要通过报废流程将其从在用资产中移除。
 *
 * 【报废对财务的影响】
 * - 报废时需要记录资产当前净值和残值回收金额
 * - 净值与残值的差额即为资产处置损失
 * - 这些数据会影响财务报表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_scrap")
public class AssetScrap extends BaseEntity {

    /** 报废ID（主键） */
    @TableId(value = "scrap_id", type = IdType.AUTO)
    private Long scrapId;

    /** 报废单号（如：BF-2024-0001） */
    private String scrapCode;

    /** 资产ID */
    private Long assetId;

    /** 资产编码（冗余字段） */
    private String assetCode;

    /** 资产名称（冗余字段） */
    private String assetName;

    // ===== 报废信息 =====

    /** 报废原因 */
    private String scrapReason;

    /** 报废类型（1正常报废 2损坏报废 3技术淘汰） */
    private String scrapType;

    /** 资产原值 */
    private BigDecimal originalValue;

    /** 报废时净值 */
    private BigDecimal currentValue;

    /** 残值回收金额 */
    private BigDecimal scrapValue;

    /** 报废日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate scrapDate;

    // ===== 审批信息 =====

    /** 审批状态（0待审批 1已通过 2已驳回 3已执行） */
    private String status;

    /** 申请人ID */
    private Long applyUserId;

    /** 申请时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;

    /** 审批人ID */
    private Long approveUserId;

    /** 审批时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime approveTime;

    /** 审批意见 */
    private String approveRemark;
}
