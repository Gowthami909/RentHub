package com.rentalmanagement.service;

import com.rentalmanagement.constant.NotificationType;
import com.rentalmanagement.dto.response.NotificationResponse;
import com.rentalmanagement.dto.response.PageResponse;

public interface NotificationService {
    void sendNotification(Long userId, String title, String message, NotificationType type);
    void notifyAdmins(String title, String message);
    PageResponse<NotificationResponse> getMyNotifications(int page, int size);
    long getUnreadCount();
    void markAllAsRead();
    void markAsRead(Long notificationId);
}
