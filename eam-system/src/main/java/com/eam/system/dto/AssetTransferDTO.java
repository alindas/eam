package com.eam.system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 资产调拨申请DTO
 *
 * 提交调拨申请时，前端需要传递的数据：
 * - 要调拨哪个资产
 * - 调入哪个部门
 * - 新的位置和保管人
 * - 调拨原因
 */
@Data
public class AssetTransferDTO {

    /** 调拨ID（审批时需要） */
    private Long transferId;

    /** 资产ID（必填） */
    @NotNull(message = "资产ID不能为空")
    private Long assetId;

    /** 调入部门ID（必填） */
    @NotNull(message = "调入部门不能为空")
    private Long toDeptId;

    /** 调入位置 */
    private String toLocation;

    /** 新保管人ID */
    private Long toCustodianId;

    /** 调拨原因 */
    private String transferReason;

    /** 审批意见（审批时使用） */
    private String approveRemark;

    /** 审批状态（1通过 2驳回，审批时使用） */
    private String status;
}
