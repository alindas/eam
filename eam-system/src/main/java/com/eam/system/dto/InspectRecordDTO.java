package com.eam.system.dto;

import com.eam.system.domain.InspectRecordItem;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 提交点检结果DTO
 *
 * 【使用场景】
 * 点检人员在现场完成点检后，提交整体结果和每项的检查值。
 * 一次提交包含：
 * 1. 任务基本信息（taskId）
 * 2. 每个检查项的实际值（items列表）
 * 3. 总结和照片（可选）
 */
@Data
public class InspectRecordDTO {

    /** 任务ID（必填） */
    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    /** 点检总结 */
    private String summary;

    /** 照片URL列表（JSON字符串） */
    private String photoUrls;

    /** 检查项结果列表 */
    private List<InspectRecordItem> items;

    /** 记录ID（审核时使用） */
    private Long recordId;

    /** 审核状态（1审核通过 2驳回） */
    private String reviewStatus;

    /** 审核意见 */
    private String reviewRemark;
}
