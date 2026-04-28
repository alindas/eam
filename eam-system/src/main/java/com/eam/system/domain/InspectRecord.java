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
 * 点检记录实体类 - 对应 inspect_record 表
 *
 * 【点检记录与任务的关系】
 * 一个点检任务完成后会生成一条点检记录。
 * 记录保存了点检的综合结果。
 * 具体每个检查项的结果保存在 InspectRecordItem 中。
 *
 * 关系链：计划 → 任务 → 记录 → 记录明细
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inspect_record")
public class InspectRecord extends BaseEntity {

    /** 记录ID */
    @TableId(value = "record_id", type = IdType.AUTO)
    private Long recordId;

    /** 任务ID */
    private Long taskId;

    /** 资产ID */
    private Long assetId;

    /** 资产编码（冗余） */
    private String assetCode;

    /** 点检人ID */
    private Long inspectorId;

    /** 点检人姓名（冗余） */
    private String inspectorName;

    /** 点检时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime inspectTime;

    /** 综合结果（0正常 1一般异常 2严重异常） */
    private String result;

    /** 异常项数量 */
    private Integer abnormalCount;

    /** 总检查项数量 */
    private Integer totalCount;

    /** 点检照片URL（JSON数组） */
    private String photoUrls;

    /** 点检总结 */
    private String summary;

    /** 审核状态（0待审核 1已审核 2已驳回） */
    private String status;

    /** 审核人ID */
    private Long reviewUserId;

    /** 审核时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reviewTime;

    /** 审核意见 */
    private String reviewRemark;
}
