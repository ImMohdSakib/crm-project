package com.sakib.crm.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "payroll")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Employee link
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private User employee;

    private String department;
    private String designation;

    // Salary Period
    private String month;   // e.g. "APRIL"
    private int year;

    // Attendance Summary (calculated from Attendance table)
    private int totalWorkingDays;
    private int presentDays;
    private int absentDays;
    private int paidLeaveDays;
    private int unpaidLeaveDays;
    private int halfDays;
    private int lateDays;
    private int overtimeHours;
    private int totalWorkingHours;

    // Salary Structure (admin sets these)
    private double basicSalary;
    private double hra;          // House Rent Allowance
    private double da;           // Dearness Allowance
    private double ta;           // Travel Allowance
    private double bonus;
    private double incentives;

    // Auto-calculated earnings
    private double grossSalary;

    // Deductions (calculated)
    private double pf;           // Provident Fund (12% of basic)
    private double esi;          // Employee State Insurance (0.75% of gross)
    private double tax;          // TDS
    private double leaveDeduction;
    private double lateDeduction;
    private double otherDeductions;

    // Final
    private double netSalary;

    // Payment info
    private String paymentStatus; // PAID / PENDING / PROCESSING
    private String paymentMode;   // BANK / CASH / UPI
    private String transactionId;
    private String remarks;

    // Dates
    private LocalDate salaryDate;

    @Column(updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.paymentStatus == null) this.paymentStatus = "PENDING";
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
