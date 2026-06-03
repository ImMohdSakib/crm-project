package com.sakib.crm.service.impl;

import com.sakib.crm.dto.NotificationDto;
import com.sakib.crm.entity.Notification;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.NotificationRepository;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    public void send(String recipientUsername, String title,
                     String message, String type, String link) {
        User recipient = userRepository.findByUsernameOrderByIdDesc(recipientUsername)
                .orElse(null);
        if (recipient == null) return;

        Notification n = Notification.builder()
                .recipient(recipient)
                .title(title)
                .message(message)
                .type(type)
                .link(link)
                .read(false)
                .build();

        notificationRepository.save(n);
    }

    @Override
    public List<NotificationDto> getMyNotifications(String username) {
        return notificationRepository
                .findByRecipient_UsernameOrderByCreatedAtDesc(username)
                .stream()
                .limit(20) // max 20 show karo
                .map(this::toDto)
                .toList();
    }

    @Override
    public long getUnreadCount(String username) {
        return notificationRepository.countByRecipient_UsernameAndReadFalse(username);
    }

    @Override
    public void markAllRead(String username) {
        notificationRepository.markAllAsRead(username);
    }

    @Override
    public void markOneRead(Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }

    private NotificationDto toDto(Notification n) {
        return NotificationDto.builder()
                .id(n.getId())
                .title(n.getTitle())
                .message(n.getMessage())
                .type(n.getType())
                .link(n.getLink())
                .read(n.isRead())
                .createdAt(n.getCreatedAt())
                .timeAgo(timeAgo(n.getCreatedAt()))
                .build();
    }

    private String timeAgo(LocalDateTime dt) {
        if (dt == null) return "";
        long mins  = ChronoUnit.MINUTES.between(dt, LocalDateTime.now());
        if (mins < 1)   return "Just now";
        if (mins < 60)  return mins + " min ago";
        long hrs = ChronoUnit.HOURS.between(dt, LocalDateTime.now());
        if (hrs < 24)   return hrs + " hr ago";
        long days = ChronoUnit.DAYS.between(dt, LocalDateTime.now());
        return days + " day" + (days > 1 ? "s" : "") + " ago";
    }

    @Override
    @Transactional
    public void clearAll(String username) {
        notificationRepository.deleteByRecipientUsername(username);
    }


    @Override
    public List<NotificationDto> getRecentActivity() {

        List<Notification> notifications =
                notificationRepository.findTop5ByOrderByCreatedAtDesc();

        return notifications.stream()
                .map(n -> NotificationDto.builder()
                        .id(n.getId())
                        .title(n.getTitle())
                        .message(n.getMessage())
                        .type(n.getType())
                        .link(n.getLink())
                        .read(n.isRead())
                        .createdAt(n.getCreatedAt())
                        .timeAgo(getTimeAgo(n.getCreatedAt())) // 👈 important
                        .build()
                )
                .toList();
    }

    private String getTimeAgo(LocalDateTime time) {
        long minutes = java.time.Duration.between(time, LocalDateTime.now()).toMinutes();

        if (minutes < 1) return "Just now";
        if (minutes < 60) return minutes + " min ago";

        long hours = minutes / 60;
        if (hours < 24) return hours + " hr ago";

        long days = hours / 24;
        return days + " days ago";
    }
}

