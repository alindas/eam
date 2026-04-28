package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 点检标准实体类 - 对应数据库中的 inspect_standard 表
 *
 * 【点检标准是什么？】
 * 点检标准相当于一个"检查模板"。
 * 比如："数控机床日常点检标准"定义了：
 * - 需要检查哪些项目（温度、振动、噪音等）
 * - 每个项目的合格范围
 * - 检查方法（目视/仪器）
 *
 * 一个标准下有多个检查项目（InspectItem），形成一对多关系。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inspect_standard")
public class InspectStandard extends BaseEntity {

    /** 标准ID */
    @TableId(value = "standard_id", type = IdType.AUTO)
    private Long standardId;

    /** 标准编码（如 STD-CNC-001） */
    private String standardCode;

    /** 标准名称 */
    private String standardName;

    /** 适用资产类别（关联字典 asset_category） */
    private String assetCategory;

    /** 点检类型（1日常 2月度 3年度 4专项） */
    private String inspectType;

    /** 标准描述 */
    private String description;

    /** 预估耗时（分钟） */
    private Integer estimatedTime;

    /** 是否需要拍照（0否 1是） */
    private String photoRequired;

    /** 状态（0正常 1停用） */
    private String status;
}
