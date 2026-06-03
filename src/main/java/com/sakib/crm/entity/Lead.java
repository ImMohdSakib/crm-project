package com.sakib.crm.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "leads")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Lead {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String company;
    private String createdBy; // admin username
//    private String assignedEmployee; // employee username
    private String priority;
    private String followupStatus;
    private Date next_followup_date;
    private Date conversion_date;
    @Column(length = 1000)
    private String notes;

    private String jobTitle;
    private String industry;
    private String source;
    private String budget;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private User assignedEmployeeId;

    @OneToOne(mappedBy = "lead")
    private Client client;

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
