package com.sakib.crm.dto;

import com.sakib.crm.entity.Client;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectDto {
    private Long id;
    private Long clientId;
    private String client_Name;
    private String project_name;
    private String description;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date deadline;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startFrom;
    private String status; // e.g., PENDING, COMPLETED, IN_PROGRESS
    private Long budget;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
