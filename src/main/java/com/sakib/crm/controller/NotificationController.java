package com.sakib.crm.controller;

import com.sakib.crm.dto.NotificationDto;
import com.sakib.crm.repository.NotificationRepository;
import com.sakib.crm.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    @Autowired
    private NotificationRepository notificationRepository;

    // Header mein use hoga
    @GetMapping("/my")
    public Map<String, Object> getMyNotifications(Authentication auth) {
        String username = auth.getName();
        List<NotificationDto> list = notificationService.getMyNotifications(username);
        long unread = notificationService.getUnreadCount(username);
        return Map.of("notifications", list, "unreadCount", unread);
    }

    // Sab read karo
    @PostMapping("/mark-all-read")
    public Map<String, String> markAllRead(Authentication auth) {
        notificationService.markAllRead(auth.getName());
        return Map.of("status", "ok");
    }

    // Ek read karo
    @PostMapping("/mark-read/{id}")
    public Map<String, String> markRead(@PathVariable Long id) {
        notificationService.markOneRead(id);
        return Map.of("status", "ok");
    }


    @PostMapping("/clear-all")
    public Map<String, String> clearAll(Authentication auth) {

        String username = auth.getName();

        notificationService.clearAll(username);

        return Map.of("status", "ok");
    }


}