package com.sakib.crm.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientDto {

    private Long id;

    // 🔥 NAME (Required)
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 50, message = "Name must be between 2 to 50 characters")
    private String name;

    // 🔥 EMAIL
    @Email(message = "Invalid email format")
    private String email;

    // 🔥 PHONE (Required + 10 digit)
    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    private String phone;

    // Optional fields
    private String company;
    private boolean active;


    // 🔥 DATE FORMAT (already correct)
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Future(message = "Next follow-up must be in future")
    private LocalDateTime nextFollowupDate;

    //  CONVERSION DATE (Past or Present)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "Conversion date cannot be future")
    private Date conversionDate;

    private String jobTitle;

    // 🔥 INDUSTRY VALIDATION
    @Pattern(regexp = "TECHNOLOGY|FINANCE|HEALTHCARE|EDUCATION|REAL_ESTATE|RETAIL|MANUFACTURING|OTHER",
            message = "Invalid industry selected")
    private String industry;

    // 🔥 SOURCE VALIDATION
    @Pattern(regexp = "WEBSITE|REFERRAL|SOCIAL_MEDIA|COLD_CALL|EMAIL_CAMPAIGN|WALK_IN|DIRECT|OTHER",
            message = "Invalid source selected")
    private String source;

    // 🔥 BUDGET (only numbers allowed)
    @Pattern(regexp = "^[0-9]*$", message = "Budget must be numeric")
    private String budget;

    // 🔥 PRIORITY
    @Pattern(regexp = "LOW|MEDIUM|HIGH", message = "Invalid priority")
    private String priority;

    // 🔥 NOTES
    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;

    private Long createdBy;
    private String CreatedByName;

    // 🔥 EMPLOYEE ID
    private Long assignedEmployeeId;

    private String employeeName;

    private Long leadId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}