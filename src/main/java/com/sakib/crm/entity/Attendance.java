package com.sakib.crm.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "attendances")
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Kis employee ka attendance hai (Many Attendance records can belong to One User)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Kaunsi date ka attendance hai (e.g., 2023-10-27)
    @Column(nullable = false)
    private LocalDate attendanceDate;

    // Time pe aaya (Check-in)
    private LocalDateTime checkInTime;

    // Time pe gaya (Check-out)
    private LocalDateTime checkOutTime;

    // Status (Present, Late, Absent, HALF_DAY, ON_LEAVE, EXCUSED etc.)
    private String status;

    // Total kaam ke ghante (Optional: can be calculated logic bhi dal sakte hain)
    private Long totalWorkingMinutes;

    // Kis IP address se check-in kiya (Real project logic for security)
    private String ipAddress;

    // Location (Optional: If tracking location)
    private String location;

    private Double latitude;
    private Double longitude;

    // Agar koi remark hai (e.g., "Late due to traffic")
    private String remarks;

    // Audit fields (Banaya kab aur update kab kiya)
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // Auto-set creation time
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    // Auto-set update time
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
