package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资产维修记录实体类 - 对应数据库中的 asset_repair 表
 *
 * 【维修管理在资产管理中的作用】
 * 本阶段先实现基本的维修记录功能（记录维修历史），
 * 完整的维修工单流转（报修→派工→维修→验收）在第五阶段扩展。
 *
 * 维修记录是评估设备健康状况的重要依据：
 * - 频繁维修的设备可能需要更换
 * - 维修成本高的设备可以考虑报废
 * - 维修历史可以帮助预测性维护
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_repair")
public class AssetRepair extends BaseEntity {

    /** 维修记录ID（主键） */
    @TableId(value = "repair_id", type = IdType.AUTO)
    private Long repairId;

    /** 维修单号（如：WX-2024-0001） */
    private String repairCode;

    /** 资产ID */
    private Long assetId;

    /** 资产编码（冗余字段） */
    private String assetCode;

    /** 资产名称（冗余字段） */
    private String assetName;

    // ===== 故障信息 =====

    /** 故障描述 */
    private String faultDescription;

    /** 故障发生时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime faultTime;

    /** 故障等级（关联字典 repair_level：1小修 2中修 3大修） */
    private String faultLevel;

    /** 报修人ID */
    private Long reportUserId;

    // ===== 维修信息 =====

    /** 维修人ID（员工ID） */
    private Long repairUserId;

    /** 维修人姓名（冗余） */
    private String repairUserName;

    /** 维修开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime repairStartTime;

    /** 维修完成时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime repairEndTime;

    /** 维修内容/处理措施 */
    private String repairContent;

    /** 维修费用 */
    private BigDecimal repairCost;

    /** 使用的备件（JSON格式） */
    private String sparePartsUsed;

    // ===== 状态信息 =====

    /** 状态（0待维修 1维修中 2已完成 3已验收） */
    private String status;

    /** 验收人ID */
    private Long acceptUserId;

    /** 验收时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime acceptTime;

    /** 验收意见 */
    private String acceptRemark;
}
