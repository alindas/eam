package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 资产调拨记录实体类 - 对应数据库中的 asset_transfer 表
 *
 * 【资产调拨是什么？】
 * 当一台设备需要从A部门转移到B部门时，就需要做一次"调拨"操作。
 * 调拨不是随便移动设备，需要经过申请→审批→执行的流程。
 *
 * 【冗余字段设计说明】
 * 注意到这里有 asset_code、asset_name、from_dept_name 等字段，
 * 这些信息其实可以通过 asset_id 和 from_dept_id 关联查询得到。
 * 但为什么还要冗余存储？
 *
 * 原因：调拨记录是历史记录，资产名称、部门名称可能会被修改。
 * 如果不冗余存储，查看历史调拨记录时，显示的会是修改后的名称，
 * 导致历史数据失真。冗余存储确保历史记录的准确性。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_transfer")
public class AssetTransfer extends BaseEntity {

    /** 调拨ID（主键） */
    @TableId(value = "transfer_id", type = IdType.AUTO)
    private Long transferId;

    /** 调拨单号（如：DB-2024-0001） */
    private String transferCode;

    /** 资产ID */
    private Long assetId;

    /** 资产编码（冗余字段） */
    private String assetCode;

    /** 资产名称（冗余字段） */
    private String assetName;

    // ===== 调出信息 =====

    /** 调出部门ID */
    private Long fromDeptId;

    /** 调出部门名称（冗余） */
    private String fromDeptName;

    /** 调出位置 */
    private String fromLocation;

    /** 原保管人ID */
    private Long fromCustodianId;

    // ===== 调入信息 =====

    /** 调入部门ID */
    private Long toDeptId;

    /** 调入部门名称（冗余） */
    private String toDeptName;

    /** 调入位置 */
    private String toLocation;

    /** 新保管人ID */
    private Long toCustodianId;

    // ===== 审批信息 =====

    /** 调拨原因 */
    private String transferReason;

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

    /** 执行时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime executeTime;
}
