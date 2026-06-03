package com.sakib.crm.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminNoteDto {

    private Long id;
    private Long assignmentId;   // linked assignment
    private String note;
    private String createdBy;
    private LocalDateTime createdAt;
}