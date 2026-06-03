package com.sakib.crm.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignmentDto {

    private Long id;

    @NotBlank(message = "Task description cannot be empty")
    private String taskDescription;

    private String status; // Default: PENDING
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date deadline;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startFrom;

    private String priority; // HIGH, MEDIUM, LOW

    private String attachments;

//    private String adminNote;

    @Pattern(regexp = "PENDING|ACCEPTED|CANCELED",
            message = "Invalid selected")
    private String isAccepted;

    private LocalDateTime acceptedAt;

    @Min(0) @Max(100)
    private Integer progress;

//    private String taskUpdate;

    private String projectUrl;

    private String projectAttachments;

//    private String responseForProject;

    private LocalDateTime createdAt;
    private String createdBy;

    private LocalDateTime updatedAt;
    private Long assignedEmployeeId;
    private String employeeName;
    private Long projectId;
    private String projectName;
    private String removedFiles;  // removed files track karne ke liye
}