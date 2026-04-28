package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典类型请求DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DictTypeDTO extends PageQuery {

    private Long dictId;

    @NotBlank(message = "字典名称不能为空")
    private String dictName;

    @NotBlank(message = "字典类型编码不能为空")
    private String dictType;

    private String status;
    private String remark;
}
