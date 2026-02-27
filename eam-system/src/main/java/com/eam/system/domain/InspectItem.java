package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 点检项目实体类 - 对应 inspect_item 表
 *
 * 【点检项目是什么？】
 * 点检项目是标准下的具体检查条目。
 * 例如"数控机床日常点检标准"下有这些项目：
 * - 主轴温度（数值型，标准55℃，上限70℃，下限20℃）
 * - 润滑油位（选择型，选项：正常/偏低/偏高）
 * - 外观检查（选择型）
 *
 * 【项目类型说明】
 * 1. 数值型：需要填写具体数字，系统自动判断是否在正常范围内
 * 2. 选择型：从预设选项中选择，如"正常"、"异常"
 * 3. 文本型：自由填写描述文字
 */
@Data
@TableName("inspect_item")
public class InspectItem {

    /** 项目ID */
    @TableId(value = "item_id", type = IdType.AUTO)
    private Long itemId;

    /** 所属标准ID */
    private Long standardId;

    /** 检查项名称 */
    private String itemName;

    /** 项目类型（1数值型 2选择型 3文本型） */
    private String itemType;

    /** 单位（℃、mm、rpm等） */
    private String unit;

    /** 标准值 */
    private String standardValue;

    /** 上限值 */
    private String upperLimit;

    /** 下限值 */
    private String lowerLimit;

    /** 检查方法 */
    private String inspectMethod;

    /** 排序号 */
    private Integer sortOrder;

    /** 是否必填（0否 1是） */
    private String required;

    /** 选择型的选项（JSON格式） */
    private String options;

    /** 创建者 */
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新者 */
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 删除标志 */
    @TableLogic
    private String delFlag;
}
