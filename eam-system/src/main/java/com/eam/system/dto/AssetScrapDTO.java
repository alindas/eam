package com.eam.system.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 资产报废申请DTO
 */
@Data
public class AssetScrapDTO {

    /** 报废ID（审批时需要） */
    private Long scrapId;

    /** 资产ID（必填） */
    @NotNull(message = "资产ID不能为空")
    private Long assetId;

    /** 报废原因 */
    private String scrapReason;

    /** 报废类型（1正常报废 2损坏报废 3技术淘汰） */
    private String scrapType;

    /** 残值回收金额 */
    private BigDecimal scrapValue;

    /** 报废日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate scrapDate;

    /** 审批意见 */
    private String approveRemark;

    /** 审批状态（1通过 2驳回） */
    private String status;
}
