package com.eam.system.service;

import com.eam.common.core.PageResult;
import com.eam.system.domain.SysNotification;

/**
 * 系统通知 Service 接口
 *
 * 【通知服务的职责】
 * 1. 查询用户的消息列表（支持按已读/未读筛选）
 * 2. 标记消息已读（单条或全部）
 * 3. 删除消息
 * 4. 获取未读消息数量（前端显示红点/角标）
 * 5. 发送通知（供其他Service调用，如 AlertService）
 */
public interface ISysNotificationService {

    /**
     * 分页查询当前用户的通知消息
     *
     * @param receiverId 接收者用户ID
     * @param isRead     已读状态（null查全部，0未读，1已读）
     * @param notifyType 通知类型（可选筛选条件）
     * @param pageNum    页码
     * @param pageSize   每页条数
     * @return 分页结果
     */
    PageResult<SysNotification> selectNotificationPage(Long receiverId, String isRead,
                                                        String notifyType, int pageNum, int pageSize);

    /**
     * 查询未读消息数量
     *
     * @param receiverId 接收者用户ID
     * @return 未读消息数量
     */
    int countUnread(Long receiverId);

    /**
     * 标记单条消息为已读
     *
     * @param notificationId 通知ID
     */
    void markAsRead(Long notificationId);

    /**
     * 标记所有消息为已读
     *
     * @param receiverId 接收者用户ID
     */
    void markAllAsRead(Long receiverId);

    /**
     * 删除通知
     *
     * @param notificationId 通知ID
     */
    void deleteNotification(Long notificationId);

    /**
     * 发送通知（供系统内部调用）
     *
     * 【方法说明】
     * 这个方法主要由预警服务（AlertService）调用，
     * 用于向指定用户发送预警/通知消息。
     *
     * @param title      标题
     * @param content    内容
     * @param notifyType 通知类型
     * @param level      紧急程度
     * @param bizType    关联业务类型
     * @param bizId      关联业务ID
     * @param receiverId 接收者用户ID
     */
    void sendNotification(String title, String content, String notifyType,
                          String level, String bizType, Long bizId, Long receiverId);
}
