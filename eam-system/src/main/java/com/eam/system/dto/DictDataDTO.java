package com.eam.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 字典数据请求DTO
 */
@Data
public class DictDataDTO {

    private Long dictCode;

    /** 排序 */
    private Integer dictSort;

    @NotBlank(message = "字典标签不能为空")
    private String dictLabel;

    @NotBlank(message = "字典值不能为空")
    private String dictValue;

    @NotBlank(message = "字典类型不能为空")
    private String dictType;

    private String cssClass;
    private String listClass;
    private String isDefault;
    private String status;
    private String remark;
}
