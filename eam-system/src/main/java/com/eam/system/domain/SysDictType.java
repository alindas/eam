package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典类型实体类 - 对应 sys_dict_type 表
 *
 * 【字典管理的设计思想】
 * 系统中有很多"选项类"的数据，如性别（男/女）、状态（正常/停用）。
 * 如果直接在代码中硬编码，修改起来很麻烦。
 *
 * 字典管理将这些选项存储在数据库中，实现动态管理。
 * 分为两个表：
 * - sys_dict_type：字典类型（如"性别"、"状态"这一类）
 * - sys_dict_data：字典数据（如"男"、"女"这些具体选项）
 *
 * 前端根据dict_type获取对应的选项列表，渲染下拉框。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_type")
public class SysDictType extends BaseEntity {

    @TableId(value = "dict_id", type = IdType.AUTO)
    private Long dictId;

    /** 字典名称（如：用户性别） */
    private String dictName;

    /** 字典类型编码（如：sys_user_sex），唯一标识 */
    private String dictType;

    /** 状态（0正常 1停用） */
    private String status;
}
