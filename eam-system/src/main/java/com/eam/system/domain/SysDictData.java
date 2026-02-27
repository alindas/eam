package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典数据实体类 - 对应 sys_dict_data 表
 * 存储每种字典类型下的具体选项值
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_data")
public class SysDictData extends BaseEntity {

    @TableId(value = "dict_code", type = IdType.AUTO)
    private Long dictCode;

    /** 排序 */
    private Integer dictSort;

    /** 字典标签（显示文本，如"男"） */
    private String dictLabel;

    /** 字典值（实际存储值，如"0"） */
    private String dictValue;

    /** 所属字典类型编码（关联sys_dict_type.dict_type） */
    private String dictType;

    /** CSS样式类名（前端用于样式展示） */
    private String cssClass;

    /** 表格回显样式（前端用） */
    private String listClass;

    /** 是否默认（Y是 N否） */
    private String isDefault;

    /** 状态（0正常 1停用） */
    private String status;
}
