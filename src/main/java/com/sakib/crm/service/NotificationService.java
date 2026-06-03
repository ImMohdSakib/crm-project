package com.sakib.crm.service;

import com.sakib.crm.dto.NotificationDto;
import java.util.List;

public interface NotificationService {

    // Notification create karo
    void send(String recipientUsername, String title, String message, String type, String link);

    // Get karo
    List<NotificationDto> getMyNotifications(String username);
    long getUnreadCount(String username);

    // Read mark karo
    void markAllRead(String username);
    void markOneRead(Long id);

    void clearAll(String username);
    List<NotificationDto> getRecentActivity();
}