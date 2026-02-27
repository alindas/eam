package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 资产借用记录实体类 - 对应数据库中的 asset_borrow 表
 *
 * 【资产借用场景】
 * 员工临时需要使用某个设备（比如检测仪器、工具等），
 * 需要先提交借用申请，审批通过后才能借出，使用完毕后归还。
 *
 * 【与调拨的区别】
 * - 调拨：资产永久转移到其他部门（变更所有权）
 * - 借用：临时借出，用完归还（所有权不变）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_borrow")
public class AssetBorrow extends BaseEntity {

    /** 借用ID（主键） */
    @TableId(value = "borrow_id", type = IdType.AUTO)
    private Long borrowId;

    /** 借用单号（如：JY-2024-0001） */
    private String borrowCode;

    /** 资产ID */
    private Long assetId;

    /** 资产编码（冗余字段） */
    private String assetCode;

    /** 资产名称（冗余字段） */
    private String assetName;

    // ===== 借用信息 =====

    /** 借用人ID（员工ID） */
    private Long borrowerId;

    /** 借用人姓名（冗余） */
    private String borrowerName;

    /** 借用人部门ID */
    private Long borrowerDeptId;

    /** 借用原因 */
    private String borrowReason;

    /** 借出日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate borrowDate;

    /** 预计归还日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expectedReturnDate;

    // ===== 归还信息 =====

    /** 实际归还日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate actualReturnDate;

    /** 归还时设备状况 */
    private String returnCondition;

    // ===== 审批信息 =====

    /** 状态（0待审批 1已借出 2已归还 3已驳回 4超期未还） */
    private String status;

    /** 审批人ID */
    private Long approveUserId;

    /** 审批时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime approveTime;

    /** 审批意见 */
    private String approveRemark;
}
