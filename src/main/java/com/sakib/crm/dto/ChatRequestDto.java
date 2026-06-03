package com.sakib.crm.dto;

import lombok.Data;

@Data
public class ChatRequestDto {
    private Long assignmentId;
    private String note;
    private String type; // "ADMIN" or "EMPLOYEE"
}
