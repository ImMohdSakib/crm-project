package com.sakib.crm.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintDto {
    private Long id;
    private Long employeeId;
    private String employeeName;
    private String title;
    private String description;
    private String category;   // WORK, SALARY, BEHAVIOR, TECHNICAL, OTHER
    private String priority;   // LOW, MEDIUM, HIGH
    private String status;     // PENDING, IN_REVIEW, RESOLVED, REJECTED
    private String adminResponse;
    private boolean anonymous;
    private LocalDateTime resolvedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}