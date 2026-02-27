package com.eam.common.core;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 实体类基类（所有数据库实体都继承这个类）
 *
 * 【设计思想】
 * 数据库表通常有一些公共字段（创建人、创建时间、更新人、更新时间等），
 * 将这些字段抽取到基类中，避免每个实体类都重复定义。
 * 这就是面向对象中"继承"的典型应用。
 *
 * 【MyBatis Plus注解说明】
 * @TableField(fill = FieldFill.INSERT) - 在插入数据时自动填充该字段
 * @TableField(fill = FieldFill.INSERT_UPDATE) - 在插入和更新时都自动填充
 * @TableLogic - 标记为逻辑删除字段（执行delete时不会真正删除，而是更新此字段）
 *
 * 【Jackson注解说明】
 * @JsonFormat - 控制JSON序列化时的日期格式
 * @JsonIgnore - 序列化为JSON时忽略此字段（不返回给前端）
 */
@Data
public class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 创建者
     * FieldFill.INSERT 表示只在插入时自动填充
     * 由MyBatis Plus的MetaObjectHandler自动设置为当前登录用户
     */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /**
     * 创建时间
     * @JsonFormat 确保返回给前端时是格式化的字符串，而非时间戳
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新者
     * FieldFill.INSERT_UPDATE 表示插入和更新时都自动填充
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除标志（0存在 1已删除）
     * @TableLogic 标记为逻辑删除字段
     * @JsonIgnore 不返回给前端（前端不需要知道这个字段）
     *
     * 【逻辑删除 vs 物理删除】
     * 物理删除：真正从数据库中删除记录（DELETE FROM table WHERE id = 1）
     * 逻辑删除：只是标记为已删除（UPDATE table SET del_flag = '1' WHERE id = 1）
     * 优点：可以恢复数据，保留操作痕迹
     * MyBatis Plus会自动处理：查询时自动加 WHERE del_flag = '0'
     */
    @TableLogic
    @JsonIgnore
    private String delFlag;
}
