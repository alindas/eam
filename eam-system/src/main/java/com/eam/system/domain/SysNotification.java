package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统通知/预警消息实体类 - 对应数据库中的 sys_notification 表
 *
 * 【站内消息系统】
 * 本系统实现了一个轻量级的站内消息功能，用于向用户推送各类预警通知。
 * 不依赖外部消息队列（如RabbitMQ），直接通过数据库存储消息。
 *
 * 【预警消息的生成方式】
 * 预警消息由 AlertService 生成，触发时机：
 * 1. 定时任务扫描（推荐）：每天凌晨执行，检查是否有到期、超期等情况
 * 2. 业务操作触发：例如备件出库后库存低于安全库存
 *
 * 【为什么不继承 BaseEntity？】
 * 因为通知消息有自己特殊的字段结构：
 * - 不需要 updateBy/updateTime（通知创建后不修改）
 * - 不需要 remark
 * - 有自己的 isRead/readTime 字段
 * 所以直接定义所有字段，不使用继承。
 */
@Data
@TableName("sys_notification")
public class SysNotification {

    /** 通知ID（主键，自增） */
    @TableId(value = "notification_id", type = IdType.AUTO)
    private Long notificationId;

    /** 通知标题 */
    private String title;

    /** 通知内容（详细的预警信息） */
    private String content;

    /**
     * 通知类型
     * 1-资产到期预警  2-点检超期预警  3-维修超时预警
     * 4-库存不足预警  5-维保提醒      6-系统通知
     */
    private String notifyType;

    /** 紧急程度（1紧急 2重要 3一般） */
    private String level;

    /**
     * 关联业务类型
     * 标识这条通知来源于哪个业务模块，方便前端跳转到对应详情页。
     * 取值：asset / inspect / repair / spare_part / maintain
     */
    private String bizType;

    /** 关联业务ID（如资产ID、任务ID等，前端可据此跳转详情） */
    private Long bizId;

    /** 发送者ID（0表示系统自动发送） */
    private Long senderId;

    /**
     * 接收者ID（关联 sys_user 表的 user_id）
     * 每条通知只有一个接收者。如果要通知多人，需要为每人生成一条记录。
     */
    private Long receiverId;

    /**
     * 是否已读（0未读 1已读）
     *
     * 【已读/未读的设计】
     * 这是站内消息最基本的状态管理。
     * 前端通常会显示未读消息数量（红点/角标），
     * 用户点击消息后调用"标记已读"接口更新此字段。
     */
    private String isRead;

    /** 阅读时间（点击查看消息时记录） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime readTime;

    /** 创建时间（即消息发送时间） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 删除标志（0正常 1已删除）
     *
     * 【@TableLogic 回顾】
     * 标记为逻辑删除字段后，调用 MyBatis Plus 的 deleteById 方法时，
     * 实际执行的是 UPDATE SET del_flag='1'，而非 DELETE。
     * 查询时自动追加 WHERE del_flag='0' 条件。
     */
    @TableLogic
    private String delFlag;
}
