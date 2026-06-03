package com.sakib.crm.service.impl;

import com.sakib.crm.dto.*;
import com.sakib.crm.entity.*;
import com.sakib.crm.repository.*;
import com.sakib.crm.service.AssignmentConversationService;
import com.sakib.crm.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssignmentConversationServiceImpl implements AssignmentConversationService {

    private final AdminNoteRepository    adminNoteRepository;
    private final EmployeeNoteRepository employeeNoteRepository;
    private final AssignmentRepository   assignmentRepository;
    private final UserRepository         userRepository;
    private final NotificationService notificationService;


    // ── mappers ──
    private ConversationMessageDto fromAdmin(AdminNote n) {
        return ConversationMessageDto.builder()
                .userName(n.getCreatedBy())
                .note(n.getNote())
                .createdAt(n.getCreatedAt())
                .type("ADMIN")
                .build();
    }

    private ConversationMessageDto fromEmployee(EmployeeNote n) {
        return ConversationMessageDto.builder()
                .userName(n.getCreatedBy())
                .note(n.getNote())
                .createdAt(n.getCreatedAt())
                .type("EMPLOYEE")
                .build();
    }

    // ── Dono messages merge + sort ──
    @Override
    public List<ConversationMessageDto> getConversation(Long assignmentId) {
        List<ConversationMessageDto> all = new ArrayList<>();

        adminNoteRepository.findByAssignmentId(assignmentId)
                .stream().map(this::fromAdmin).forEach(all::add);

        employeeNoteRepository.findByAssignmentId(assignmentId)
                .stream().map(this::fromEmployee).forEach(all::add);

        all.sort(Comparator.comparing(ConversationMessageDto::getCreatedAt));
        return all;
    }

    // ── Admin message save + employee ko notify ──
    @Override
    public ConversationMessageDto saveAdminNote(Long assignmentId, String note, String username) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        AdminNote saved = adminNoteRepository.save(
                AdminNote.builder()
                        .assignment(assignment)
                        .note(note)
                        .createdBy(username)
                        .build()
        );

        // Employee ko notify karo
        User employee = assignment.getAssignedEmployeeId();
        if (employee != null) {
            notificationService.send(
                    employee.getUsername(),
                    "New Admin Message",
                    username + ": " + note,
                    "ASSIGNMENT",
                    "/assignment/conversation/" + assignmentId
            );
        }

        return fromAdmin(saved);
    }

    // ── Employee message save + sabhi admins ko notify ──
    @Override
    public ConversationMessageDto saveEmployeeNote(Long assignmentId, String note, String username) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        EmployeeNote saved = employeeNoteRepository.save(
                EmployeeNote.builder()
                        .assignment(assignment)
                        .note(note)
                        .createdBy(username)
                        .build()
        );

        // Sabhi admins ko notify karo
        userRepository.findAllByRole(Role.ADMIN).forEach(admin ->
                notificationService.send(
                        admin.getUsername(),
                        "New Employee Update",
                        username + ": " + note,
                        "ASSIGNMENT",
                        "/assignment/conversation/" + assignmentId
                )
        );

        return fromEmployee(saved);
    }


}
