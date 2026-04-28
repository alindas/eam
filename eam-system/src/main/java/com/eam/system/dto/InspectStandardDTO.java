package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 点检标准查询/新增DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InspectStandardDTO extends PageQuery {

    /** 标准ID（修改时必填） */
    private Long standardId;

    /** 标准编码 */
    @NotBlank(message = "标准编码不能为空")
    private String standardCode;

    /** 标准名称 */
    @NotBlank(message = "标准名称不能为空")
    private String standardName;

    /** 适用资产类别 */
    private String assetCategory;

    /** 点检类型 */
    private String inspectType;

    /** 标准描述 */
    private String description;

    /** 预估耗时（分钟） */
    private Integer estimatedTime;

    /** 是否需要拍照 */
    private String photoRequired;

    /** 状态 */
    private String status;

    /** 备注 */
    private String remark;
}
