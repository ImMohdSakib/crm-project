package com.sakib.crm.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AttendanceDto {

    private Long id;

    // Sirf ID bhejna better rehta hai frontend se backend mapping ke liye
    private Long userId;

    // Agar display karna ho toh name bhi le lo
    private String employeeName;

    private LocalDate attendanceDate;
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime checkInTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime checkOutTime;
    private String status;
    private Long totalWorkingMinutes;
    private String workingTimeFormatted;
    private String ipAddress;
    private String location;
    private String remarks;
    private Double latitude;
    private Double longitude;
}
