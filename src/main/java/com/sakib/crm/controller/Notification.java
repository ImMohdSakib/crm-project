package com.sakib.crm.controller;

import com.sakib.crm.dto.NotificationDto;
import com.sakib.crm.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;
@Controller
@RequestMapping("/notification")
public class Notification {
    @Autowired
    private NotificationService notificationService;

    @GetMapping("/all")
    public String allNotificationsPage(Model model, Authentication auth) {
        String username = auth.getName();
        List<NotificationDto> list = notificationService.getMyNotifications(username);

        // Stats
        long total    = list.size();
        long unread   = list.stream().filter(n -> !n.isRead()).count();
        long assign   = list.stream().filter(n -> "ASSIGNMENT".equals(n.getType())).count();
        long complaint= list.stream().filter(n -> "COMPLAINT".equals(n.getType())).count();
        long lead     = list.stream().filter(n -> "LEAD".equals(n.getType())).count();

        model.addAttribute("notifications", list);
        model.addAttribute("stats", List.of(
                Map.of("type","TOTAL",      "label","Total",      "count", total),
                Map.of("type","UNREAD",     "label","Unread",     "count", unread),
                Map.of("type","ASSIGNMENT", "label","Assignments","count", assign),
                Map.of("type","COMPLAINT",  "label","Complaints", "count", complaint),
                Map.of("type","LEAD",       "label","Leads",      "count", lead)
        ));
        model.addAttribute("notifications", list);
        model.addAttribute("complaints", list);  // ✅ agar template complaints expect karta hai
        model.addAttribute("admin");  // ✅ null nahi
        return "notification/all-notifications";
    }
}
