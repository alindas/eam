package com.eam.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eam.common.core.PageResult;
import com.eam.system.domain.SysNotification;
import com.eam.system.mapper.SysNotificationMapper;
import com.eam.system.service.ISysNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 系统通知 Service 实现类
 *
 * 【站内消息的设计思路】
 * 站内消息是最简单的通知方式，直接通过数据库表存储和查询。
 *
 * 消息流转过程：
 * 1. 预警服务/系统操作 → 调用 sendNotification 方法 → 插入消息记录
 * 2. 用户登录后 → 查询未读消息数量 → 显示红点/角标
 * 3. 用户点击消息 → 查看详情 → 标记为已读
 * 4. 用户可以删除不需要的消息
 *
 * 【扩展方向】
 * - WebSocket 实时推送：用户在线时直接推送消息，无需刷新页面
 * - 邮件通知：重要预警同时发送邮件
 * - 短信通知：紧急预警发送短信
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysNotificationServiceImpl extends ServiceImpl<SysNotificationMapper, SysNotification>
        implements ISysNotificationService {

    private final SysNotificationMapper notificationMapper;

    @Override
    public PageResult<SysNotification> selectNotificationPage(Long receiverId, String isRead,
                                                               String notifyType, int pageNum, int pageSize) {
        Page<SysNotification> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<SysNotification> queryWrapper = new LambdaQueryWrapper<>();
        // 只查询当前用户的消息
        queryWrapper.eq(SysNotification::getReceiverId, receiverId);
        // 可选：按已读状态过滤
        queryWrapper.eq(StringUtils.hasText(isRead), SysNotification::getIsRead, isRead);
        // 可选：按通知类型过滤
        queryWrapper.eq(StringUtils.hasText(notifyType), SysNotification::getNotifyType, notifyType);
        // 按创建时间降序（最新消息在最前面）
        queryWrapper.orderByDesc(SysNotification::getCreateTime);

        Page<SysNotification> resultPage = notificationMapper.selectPage(page, queryWrapper);
        return PageResult.of(resultPage.getTotal(), resultPage.getRecords());
    }

    /**
     * 查询未读消息数量
     *
     * 【用途】
     * 前端通常在顶部导航栏显示一个消息图标 + 红色数字角标。
     * 这个方法返回的就是那个数字。
     * 前端可以定时轮询（如每30秒调用一次）获取最新未读数量。
     */
    @Override
    public int countUnread(Long receiverId) {
        LambdaQueryWrapper<SysNotification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysNotification::getReceiverId, receiverId);
        queryWrapper.eq(SysNotification::getIsRead, "0"); // 未读

        /*
         * 【selectCount 返回 Long 类型】
         * MyBatis Plus 的 selectCount 返回 Long，这里转为 int。
         * Math.toIntExact() 会在值超出 int 范围时抛出 ArithmeticException。
         * 对于消息数量来说，不可能超过 int 范围（21亿），所以是安全的。
         */
        return Math.toIntExact(notificationMapper.selectCount(queryWrapper));
    }

    /**
     * 标记单条消息为已读
     *
     * 【实现说明】
     * 将 isRead 设为 "1"，并记录阅读时间。
     */
    @Override
    public void markAsRead(Long notificationId) {
        SysNotification notification = notificationMapper.selectById(notificationId);
        if (notification != null && "0".equals(notification.getIsRead())) {
            notification.setIsRead("1");
            notification.setReadTime(LocalDateTime.now());
            notificationMapper.updateById(notification);
        }
    }

    /**
     * 一键标记所有消息为已读
     *
     * 【LambdaUpdateWrapper 用法】
     * 与 LambdaQueryWrapper 类似，但用于 UPDATE 操作。
     * .set(column, value)  → SET is_read = '1'
     * .eq(column, value)   → WHERE receiver_id = ? AND is_read = '0'
     *
     * 使用 UpdateWrapper 可以直接构造 UPDATE 语句，
     * 不需要先查询再修改，性能更好。
     */
    @Override
    public void markAllAsRead(Long receiverId) {
        LambdaUpdateWrapper<SysNotification> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(SysNotification::getIsRead, "1");
        updateWrapper.set(SysNotification::getReadTime, LocalDateTime.now());
        updateWrapper.eq(SysNotification::getReceiverId, receiverId);
        updateWrapper.eq(SysNotification::getIsRead, "0"); // 只更新未读的

        notificationMapper.update(null, updateWrapper);
        log.info("用户[{}]的所有消息已标记为已读", receiverId);
    }

    @Override
    public void deleteNotification(Long notificationId) {
        notificationMapper.deleteById(notificationId);
    }

    /**
     * 发送通知（供内部服务调用）
     *
     * 【调用者】
     * 主要由 AlertServiceImpl 调用，用于发送预警通知。
     * 也可以由其他业务 Service 调用，如维修工单状态变更通知等。
     *
     * 【参数说明】
     * @param title      通知标题（如"库存不足预警"）
     * @param content    通知内容（如"备件[三相电机]当前库存3，低于安全库存5"）
     * @param notifyType 通知类型编码（1-6，对应字典 notify_type）
     * @param level      紧急程度（1紧急 2重要 3一般）
     * @param bizType    业务类型标识（如 spare_part）
     * @param bizId      业务ID（如备件ID），前端可据此跳转详情页
     * @param receiverId 接收者的用户ID
     */
    @Override
    public void sendNotification(String title, String content, String notifyType,
                                  String level, String bizType, Long bizId, Long receiverId) {
        SysNotification notification = new SysNotification();
        notification.setTitle(title);
        notification.setContent(content);
        notification.setNotifyType(notifyType);
        notification.setLevel(level);
        notification.setBizType(bizType);
        notification.setBizId(bizId);
        notification.setSenderId(0L); // 系统发送
        notification.setReceiverId(receiverId);
        notification.setIsRead("0"); // 默认未读
        notification.setCreateTime(LocalDateTime.now());

        notificationMapper.insert(notification);
        log.info("发送通知给用户[{}]：{}", receiverId, title);
    }
}
