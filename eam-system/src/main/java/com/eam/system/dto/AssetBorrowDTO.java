package com.eam.system.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 资产借用申请DTO
 */
@Data
public class AssetBorrowDTO {

    /** 借用ID（归还、审批时需要） */
    private Long borrowId;

    /** 资产ID（必填） */
    @NotNull(message = "资产ID不能为空")
    private Long assetId;

    /** 借用人ID */
    @NotNull(message = "借用人不能为空")
    private Long borrowerId;

    /** 借用原因 */
    private String borrowReason;

    /** 预计归还日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expectedReturnDate;

    /** 归还时设备状况（归还时填写） */
    private String returnCondition;

    /** 审批意见 */
    private String approveRemark;

    /** 审批状态（1通过/借出 3驳回） */
    private String status;
}
