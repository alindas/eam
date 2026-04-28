package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资产折旧记录实体类 - 对应数据库中的 asset_depreciation 表
 *
 * 【什么是折旧？】
 * 固定资产（如设备、车辆）随着使用时间的增长，价值会逐年减少。
 * 折旧就是用会计方法，将资产的价值逐年分摊到成本中。
 *
 * 【折旧方法简介】
 * 1. 直线法（Straight-Line）：
 *    每年折旧金额 = (原值 - 残值) ÷ 使用年限
 *    特点：每年折旧金额相同，计算简单
 *    例如：原值10万，残值5%，10年使用期
 *    → 每年折旧 = (100000 - 5000) ÷ 10 = 9500元
 *
 * 2. 双倍余额递减法（Double-Declining Balance）：
 *    年折旧率 = 2 ÷ 使用年限 × 100%
 *    年折旧额 = 期初净值 × 年折旧率
 *    特点：前几年折旧多，后几年折旧少
 *    最后两年改为直线法（平均分摊剩余净值）
 *
 * 【为什么不继承BaseEntity？】
 * 折旧记录是系统自动生成的计算结果，不需要update_by、del_flag等字段。
 * 折旧记录一旦生成通常不修改也不删除（保证财务数据的完整性）。
 */
@Data
@TableName("asset_depreciation")
public class AssetDepreciation implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 折旧记录ID（主键） */
    @TableId(value = "depreciation_id", type = IdType.AUTO)
    private Long depreciationId;

    /** 资产ID */
    private Long assetId;

    /** 资产编码（冗余字段） */
    private String assetCode;

    // ===== 折旧信息 =====

    /** 折旧年份（如：2024） */
    private Integer depreciationYear;

    /** 折旧月份（1-12） */
    private Integer depreciationMonth;

    /** 折旧方法 */
    private String depreciationMethod;

    /** 资产原值 */
    private BigDecimal originalValue;

    /** 期初净值（该月初的资产净值） */
    private BigDecimal beginValue;

    /** 本期折旧金额 */
    private BigDecimal depreciationAmount;

    /** 累计折旧金额 */
    private BigDecimal accumulatedAmount;

    /** 期末净值（该月末的资产净值 = 期初净值 - 本期折旧金额） */
    private BigDecimal endValue;

    /** 创建者 */
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
