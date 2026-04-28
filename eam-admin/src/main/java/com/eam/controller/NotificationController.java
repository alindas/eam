package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.SysNotification;
import com.eam.system.service.IAlertService;
import com.eam.system.service.ISysNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 通知管理控制器
 *
 * 【站内消息 + 预警管理】
 * 本控制器整合了两部分功能：
 * 1. 消息查询和管理（查看、标记已读、删除）
 * 2. 预警触发（手动执行预警检查）
 *
 * 【userId 的获取方式说明】
 * 在实际项目中，当前登录用户的 userId 应该从 SecurityContext 中获取：
 *   Long userId = SecurityUtils.getCurrentUserId();
 * 本项目为简化演示，暂时从请求参数中传入 userId。
 * 后续可以优化为自动从 Token 中解析。
 *
 * 【API路径】
 * /api/notification/xxx
 */
@RestController
@RequestMapping("/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final ISysNotificationService notificationService;
    private final IAlertService alertService;

    /**
     * 查询我的消息列表
     * GET /api/notification/list
     *
     * @param receiverId 接收者用户ID（实际应从Token中获取）
     * @param isRead     已读状态：null全部 / 0未读 / 1已读
     * @param notifyType 通知类型（可选）
     * @param pageNum    页码
     * @param pageSize   每页条数
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('notification:message:list')")
    public Result<PageResult<SysNotification>> list(
            @RequestParam Long receiverId,
            @RequestParam(required = false) String isRead,
            @RequestParam(required = false) String notifyType,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<SysNotification> pageResult = notificationService.selectNotificationPage(
                receiverId, isRead, notifyType, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询未读消息数量
     * GET /api/notification/unread-count
     *
     * 【用途】
     * 前端在顶部导航栏显示未读消息角标数字。
     * 建议前端每30秒轮询一次此接口，或使用 WebSocket 实时推送。
     */
    @GetMapping("/unread-count")
    @PreAuthorize("hasAuthority('notification:message:list')")
    public Result<Integer> unreadCount(@RequestParam Long receiverId) {
        int count = notificationService.countUnread(receiverId);
        return Result.success(count);
    }

    /**
     * 标记消息为已读
     * PUT /api/notification/read/{notificationId}
     */
    @PutMapping("/read/{notificationId}")
    @PreAuthorize("hasAuthority('notification:message:read')")
    public Result<Void> markAsRead(@PathVariable Long notificationId) {
        notificationService.markAsRead(notificationId);
        return Result.successMsg("已标记为已读");
    }

    /**
     * 一键全部标记已读
     * PUT /api/notification/read-all
     */
    @PutMapping("/read-all")
    @PreAuthorize("hasAuthority('notification:message:read')")
    public Result<Void> markAllAsRead(@RequestParam Long receiverId) {
        notificationService.markAllAsRead(receiverId);
        return Result.successMsg("已全部标记为已读");
    }

    /**
     * 删除消息
     * DELETE /api/notification/{notificationId}
     */
    @DeleteMapping("/{notificationId}")
    @PreAuthorize("hasAuthority('notification:message:remove')")
    public Result<Void> remove(@PathVariable Long notificationId) {
        notificationService.deleteNotification(notificationId);
        return Result.successMsg("删除成功");
    }

    /**
     * 手动执行预警检查
     * POST /api/notification/check-alerts
     *
     * 【使用场景】
     * 管理员可以在界面上手动点击"执行预警检查"按钮，
     * 立即扫描所有预警规则并生成预警消息。
     *
     * 在生产环境中，这个操作通常由定时任务自动执行（如每天8点），
     * 此接口只是提供了手动触发的能力。
     */
    @PostMapping("/check-alerts")
    @PreAuthorize("hasAuthority('notification:alert:list')")
    @Log(title = "手动预警检查", businessType = Constants.BUSINESS_TYPE_OTHER)
    public Result<Void> checkAlerts() {
        alertService.executeAllAlerts();
        return Result.successMsg("预警检查已执行完毕，请查看消息列表");
    }
}
