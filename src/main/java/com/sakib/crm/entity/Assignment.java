package com.sakib.crm.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne
    @JoinColumn(name = "assigned_employee_id")
    private User assignedEmployeeId;

    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project projectId;

    @Column(name = "task_description", columnDefinition = "TEXT")
    private String taskDescription;

    @Column(name = "status")
    private String status; // e.g., PENDING, COMPLETED, IN_PROGRESS

    @Column(name = "deadline")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date deadline;

    @Column(name = "start_from")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startFrom;

    @Column(name = "priority")
    private String priority; // e.g., HIGH, MEDIUM, LOW

    @Column(name = "attachments", columnDefinition = "TEXT")
    private String attachments; // Files ke paths ya JSON string ke liye

//    @Column(name = "admin_note", columnDefinition = "TEXT")
//    private String adminNote;

    @Column(name = "is_accepted")
    private String isAccepted;

    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    @Column(name = "progress")
    private Integer progress; // Percentage (0-100) ke liye

//    @Column(name = "task_update", columnDefinition = "TEXT")
//    private String taskUpdate;

    @Column(name = "project_url")
    private String projectUrl;

    @Column(name = "project_attachments", columnDefinition = "TEXT")
    private String projectAttachments;

//    @Column(name = "response_for_project", columnDefinition = "TEXT")
//    private String responseForProject;
    private String createdBy;


    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Automating timestamps
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }




}
