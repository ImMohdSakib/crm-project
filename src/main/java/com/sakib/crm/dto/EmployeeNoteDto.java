package com.sakib.crm.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeNoteDto {
    private Long id;
    private Long assignmentId;
    private String note;
    private String createdBy;
    private LocalDateTime createdAt;

//    For All Notes of all Assignments
    private String assignmentTask;   // assignment ki task description
    private String employeeName;     // employee ka naam
    private String assignmentStatus; // assignment ka status
    private String priority;         // assignment ki priority
    private String projectName;
}