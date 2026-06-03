package com.sakib.crm.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PayrollDto {
    private Long id;
    private Long employeeId;
    private String employeeName;
    private String department;
    private String designation;

    private String month;
    private int year;

    // Attendance
    private int totalWorkingDays;
    private int presentDays;
    private int absentDays;
    private int paidLeaveDays;
    private int unpaidLeaveDays;
    private int halfDays;
    private int lateDays;
    private int overtimeHours;
    private int totalWorkingHours;

    // Salary inputs
    private double basicSalary;
    private double hra;
    private double da;
    private double ta;
    private double bonus;
    private double incentives;

    // Calculated
    private double grossSalary;
    private double pf;
    private double esi;
    private double tax;
    private double leaveDeduction;
    private double lateDeduction;
    private double otherDeductions;
    private double netSalary;

    // Payment
    private String paymentStatus;
    private String paymentMode;
    private String transactionId;
    private String remarks;
    private LocalDate salaryDate;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
