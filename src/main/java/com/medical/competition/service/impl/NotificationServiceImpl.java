package com.medical.competition.service.impl;

import com.medical.competition.service.NotificationService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 通知服务实现
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    @Override
    public List<?> getUserNotifications(Long userId, Boolean unreadOnly) {
        // TODO: 实现通知列表查询
        return new ArrayList<>();
    }

    @Override
    public void markAsRead(Long notificationId) {
        // TODO: 实现标记为已读
    }

    @Override
    public void markAllAsRead(Long userId) {
        // TODO: 实现标记全部为已读
    }

    @Override
    public Integer getUnreadCount(Long userId) {
        // TODO: 实现未读数量查询
        return 0;
    }

    @Override
    public void sendNotification(Long userId, String title, String content, String type) {
        // TODO: 实现发送通知
    }
}
