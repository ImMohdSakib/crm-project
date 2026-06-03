package com.sakib.crm.dto;

import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Date;


// DTO frontend se data receive krne ka kaam krta hai...
@Getter
@Setter
public class LeadDto {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String company;
    private String priority;
    private String followupStatus;
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private Date nextFollowupDate;
    private Date conversionDate;
    @Column(length = 1000)
    private String notes;
    private String jobTitle;
    private String industry;
    private String source;
    private String budget;
    private Long employeeId;
    private String employeeName;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
