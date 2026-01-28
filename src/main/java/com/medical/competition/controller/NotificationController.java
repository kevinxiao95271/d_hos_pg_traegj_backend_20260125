package com.medical.competition.controller;

import com.medical.competition.common.Result;
import com.medical.competition.service.NotificationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * 通知消息控制器
 */
@Api(tags = "通知消息管理")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @ApiOperation(value = "获取我的通知消息", notes = "获取当前用户的通知消息列表，支持仅显示未读消息")
    @GetMapping
    public Result<?> getMyNotifications(
            @ApiParam(value = "仅显示未读") @RequestParam(defaultValue = "false") Boolean unreadOnly) {
        String userIdStr = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = Long.parseLong(userIdStr);
        return Result.success(notificationService.getUserNotifications(userId, unreadOnly));
    }

    @ApiOperation(value = "标记通知为已读", notes = "标记指定的通知消息为已读")
    @PostMapping("/{notificationId}/read")
    public Result<Void> markAsRead(
            @ApiParam(value = "通知ID", required = true) @PathVariable Long notificationId) {
        notificationService.markAsRead(notificationId);
        return Result.success();
    }

    @ApiOperation(value = "标记所有通知为已读", notes = "标记当前用户的所有通知消息为已读")
    @PostMapping("/read-all")
    public Result<Void> markAllAsRead() {
        String userIdStr = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = Long.parseLong(userIdStr);
        notificationService.markAllAsRead(userId);
        return Result.success();
    }

    @ApiOperation(value = "获取未读通知数量", notes = "获取当前用户的未读通知消息数量")
    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount() {
        String userIdStr = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = Long.parseLong(userIdStr);
        return Result.success(notificationService.getUnreadCount(userId));
    }
}