package com.medical.competition.service;

import java.util.List;

/**
 * 通知服务接口
 */
public interface NotificationService {
    
    /**
     * 获取用户通知
     */
    List<?> getUserNotifications(Long userId, Boolean unreadOnly);
    
    /**
     * 标记为已读
     */
    void markAsRead(Long notificationId);
    
    /**
     * 标记全部为已读
     */
    void markAllAsRead(Long userId);
    
    /**
     * 获取未读数量
     */
    Integer getUnreadCount(Long userId);
    
    /**
     * 发送通知
     */
    void sendNotification(Long userId, String title, String content, String type);
}