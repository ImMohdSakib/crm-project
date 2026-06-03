package com.sakib.crm.dto;

import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LeaveDto {

    private Long id;

    //  User Info
    private Long userId;
    private String employeeName;

    //  Leave Type
    private String leaveType;

    //  Date Range
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private Long totalDays;

    //  Reason
    private String reason;

    //  Status
    private String status;

    //  Approval Info
    private Long approvedById;
    private String approvedByName;
    private LocalDateTime approvedAt;

    //  Rejection
    private String rejectionReason;

    //  Flags
    private Boolean isEmergency;
//    private Boolean isHalfDay;
//    private String halfDayType;

    //  Attachment
    private String attachmentUrl;

    //  Contact Info
    private String contactNumber;
    private String alternateContact;

    //  Work Handover
    private Long handoverEmployeeId;
    private String handoverEmployeeName;
    private Long handoverProjectId;
    private String handoverToProjectName;

//  Ye field Listing me dikhayega ki kis project ke liye handover hai, aur kisko handover ho raha hai (username)
    private String handoverUsername;
    private String workNotes;


    //  Admin Notes
    private String adminRemarks;


    //  Priority
    private String priority;

    //  Location
    private String leaveLocation;

    //  Audit
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    //  UI Helper (optional but useful)
    private String totalDaysFormatted;
}