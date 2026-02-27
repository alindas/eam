package com.eam.system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 资产维修记录DTO
 */
@Data
public class AssetRepairDTO {

    /** 维修记录ID（修改/验收时需要） */
    private Long repairId;

    /** 资产ID（必填） */
    @NotNull(message = "资产ID不能为空")
    private Long assetId;

    /** 故障描述 */
    private String faultDescription;

    /** 故障等级 */
    private String faultLevel;

    /** 维修人ID */
    private Long repairUserId;

    /** 维修内容 */
    private String repairContent;

    /** 维修费用 */
    private BigDecimal repairCost;

    /** 使用的备件（JSON格式） */
    private String sparePartsUsed;

    /** 状态 */
    private String status;

    /** 验收意见（验收时填写） */
    private String acceptRemark;

    private String remark;
}
