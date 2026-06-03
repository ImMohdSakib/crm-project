package com.sakib.crm.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String phone;
    private String company;
    private boolean active = true;
    private LocalDateTime nextFollowupDate;
    private Date conversionDate;
    private String jobTitle;
    private String industry;
    private String source;
    private String budget;
    private String priority;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(length = 1000)
    private String notes;

    // Same employee who handled lead
    @ManyToOne
    @JoinColumn(name = "employee_id")
    private User assignedEmployeeId;

    // Reference to original lead
    @OneToOne
    @JoinColumn(name = "lead_id")
    private Lead lead;

    // 🔥 Auto Set Created & Updated
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}