package com.sakib.crm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "leaves")
public class Leave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //  Employee
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    //  Leave Type (SICK, CASUAL, PAID, etc.)
    private String leaveType;

    //  Date Range
    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    //  Total Days
    private Long totalDays;

    //  Reason
    @Column(length = 500)
    private String reason;

    //  Status (PENDING, APPROVED, REJECTED)
    private String status;

    //  Approved / Rejected By (Admin)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    private LocalDateTime approvedAt;

    //  Rejection Reason
    private String rejectionReason;

    //  Emergency Leave
    private Boolean isEmergency;

    //  Half Day
//    private Boolean isHalfDay;

    //  Half Day Type (FIRST_HALF / SECOND_HALF)
//    private String halfDayType;

    //  Attachment (Medical proof etc.)
    private String attachmentUrl;

    //  Contact during leave
    private String contactNumber;

    //  Alternate person / handover
    @ManyToOne
    @JoinColumn(name = "handover_employee_id")
    private User handoverEmployeeId;

    @ManyToOne
    @JoinColumn(name = "handover_to_project_id")
    private Project handoverToProjectId;

    //  Work notes / instructions
    private String workNotes;

    //  HR/Admin remarks
    private String adminRemarks;


    //  Priority (LOW, MEDIUM, HIGH)
    private String priority;

    //  Location (Out of station etc.)
    private String leaveLocation;

    //  Backup Email / Contact
    private String alternateContact;

    //  Audit Fields
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    //  Soft Delete (Industry use)
    private Boolean isDeleted;

    //  Auto timestamps
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();

        if (status == null) {
            status = "PENDING"; // default
        }

        if (isDeleted == null) {
            isDeleted = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}