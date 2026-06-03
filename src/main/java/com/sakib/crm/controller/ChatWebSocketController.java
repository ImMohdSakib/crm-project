package com.sakib.crm.controller;

import com.sakib.crm.dto.AssignmentDto;
import com.sakib.crm.dto.ChatRequestDto;
import com.sakib.crm.dto.ConversationMessageDto;
import com.sakib.crm.entity.Assignment;
import com.sakib.crm.repository.AssignmentRepository;
import com.sakib.crm.service.AssignmentConversationService;
import com.sakib.crm.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/assignment/conversation")
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final AssignmentConversationService conversationService;
    private final AssignmentRepository assignmentRepository;
    private final AssignmentService assignmentService;

    // 1. Page Load: HTML page dikhane ke liye
    @GetMapping("/{id}")
    public String viewConversation(@PathVariable Long id, Model model,
                                   @AuthenticationPrincipal UserDetails userDetails) {
        Assignment assignment = assignmentRepository.findById(id).orElseThrow();
        AssignmentDto assignmentDto = assignmentService.getAssignmentById(id);
        model.addAttribute("assignment", assignment);
        model.addAttribute("assignmentDto", assignmentDto);
        model.addAttribute("isAdmin", userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        return "assignment/assignment-conversation";
    }

    // 2. IMPORTANT: Purane messages DB se load karne ke liye (AJAX call ke liye)
    // Yeh method missing tha, isliye refresh par messages nahi dikh rahe the
    @GetMapping("/messages/{id}")
    @ResponseBody // JSON return karne ke liye zaroori hai
    public List<ConversationMessageDto> getMessages(@PathVariable Long id) {
        return conversationService.getConversation(id);
    }

    // 3. WebSocket: Real-time message bhejkar DB mein save karne ke liye
    @MessageMapping("/chat.send")
    public void handleChatMessage(@Payload ChatRequestDto request, Principal principal) {
        String username = principal.getName();
        ConversationMessageDto savedMsg;

        // Service layer pehle DB mein save karegi, phir object return karegi
        if ("ADMIN".equals(request.getType())) {
            savedMsg = conversationService.saveAdminNote(request.getAssignmentId(), request.getNote(), username);
        } else {
            savedMsg = conversationService.saveEmployeeNote(request.getAssignmentId(), request.getNote(), username);
        }

        // DB mein save hone ke baad, sabhi connected users ko broadcast karein
        messagingTemplate.convertAndSend("/topic/assignment/" + request.getAssignmentId(), savedMsg);
    }
}
