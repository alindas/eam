package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 点检记录明细实体类 - 对应 inspect_record_item 表
 *
 * 【为什么需要明细表？】
 * 一次点检包含多个检查项（温度、振动、外观等），
 * 每个检查项都有独立的检测值和判断结果。
 * 明细表就是记录每个检查项的具体情况。
 *
 * 例如：
 * 记录ID=1（数控机床A的日常点检）
 * 明细1：主轴温度 → 实际58℃ → 正常（在20~70范围内）
 * 明细2：主轴振动 → 实际5.0mm/s → 异常（超过上限4.5）
 * 明细3：润滑油位 → 正常 → 正常
 */
@Data
@TableName("inspect_record_item")
public class InspectRecordItem {

    /** 明细ID */
    @TableId(value = "record_item_id", type = IdType.AUTO)
    private Long recordItemId;

    /** 记录ID */
    private Long recordId;

    /** 点检项目ID */
    private Long itemId;

    /** 检查项名称（冗余） */
    private String itemName;

    /** 标准值（冗余） */
    private String standardValue;

    /** 实际值/实际结果 */
    private String actualValue;

    /** 是否正常（0正常 1异常） */
    private String isNormal;

    /** 异常等级（1一般 2严重） */
    private String abnormalLevel;

    /** 异常描述 */
    private String abnormalDesc;

    /** 该项拍照URL */
    private String photoUrl;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
