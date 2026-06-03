package com.sakib.crm.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ConversationMessageDto {
    private String userName;
    private String note;
    private LocalDateTime createdAt;
    private String type; // "ADMIN" or "EMPLOYEE"
}
