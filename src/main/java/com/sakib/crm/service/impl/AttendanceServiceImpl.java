package com.sakib.crm.service.impl;

import com.sakib.crm.dto.AttendanceDto;
import com.sakib.crm.entity.Attendance;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.AttendanceRepository;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.AttendanceService;
import com.sakib.crm.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private NotificationService notificationService;

    // Entity to DTO Mapper (Inside Service class as requested)
    public AttendanceDto mapToDto(Attendance attendance) {
        AttendanceDto dto = new AttendanceDto();
        dto.setId(attendance.getId());
        dto.setUserId(attendance.getUser().getId());
        dto.setEmployeeName(attendance.getUser().getName()); // User se name le rahe hain
        dto.setAttendanceDate(attendance.getAttendanceDate());
        dto.setCheckInTime(attendance.getCheckInTime());
        dto.setCheckOutTime(attendance.getCheckOutTime());
        dto.setStatus(attendance.getStatus());
//        dto.setTotalWorkingMinutes(attendance.getTotalWorkingMinutes());

        // ✅ Raw minutes bhi bhejo (future use ke liye)
        Long totalMinutes = attendance.getTotalWorkingMinutes();
        dto.setTotalWorkingMinutes(totalMinutes);

        // ✅ Formatted time (MAIN DISPLAY)
        if (totalMinutes != null) {
            long hours = totalMinutes / 60;
            long minutes = totalMinutes % 60;

            String formatted = hours + " hr " + minutes + " min";
            dto.setWorkingTimeFormatted(formatted);
        }


        dto.setRemarks(attendance.getRemarks());
        return dto;
    }




    @Override
    public AttendanceDto checkIn(Long userId, String ipAddress, Double latitude, Double longitude) {
        // 1. User ko fetch karo
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        // 2. Current Date fetch karo
        LocalDate today = LocalDate.now();

        // 3. Check karo ki aaj ka attendance already marked toh nahi hai
        // Agar hai toh error throw karo (Duplicate Check-in roko)
        if (attendanceRepository.findByUserAndAttendanceDate(user, today).isPresent()) {
            throw new RuntimeException("Attendance already marked for today!");
        }

        // 4. Naya Attendance object banao
        Attendance attendance = new Attendance();
        attendance.setUser(user);
        attendance.setAttendanceDate(today);

        LocalDateTime checkInTime = LocalDateTime.now();
        attendance.setCheckInTime(checkInTime);

        // --- IP ADDRESS SET KARNA (New Logic) ---
        attendance.setIpAddress(ipAddress);

        // LOCATION SAVE KARO
        attendance.setLatitude(latitude);
        attendance.setLongitude(longitude);


        // 5. Status Logic (Real-life Scenario)
        // Maan lo office time 10:00 AM hai. Agar 10:00 ke baad aaya toh LATE, else PRESENT
        LocalTime officeStartTime = LocalTime.of(10, 0); // 10:00 AM
        LocalTime currentTime = LocalTime.now();

        if (currentTime.isAfter(officeStartTime)) {
            attendance.setStatus("LATE");
        } else {
            attendance.setStatus("PRESENT");
        }

        // IP Address ya other fields yahan set kar sakte ho
        // attendance.setIpAddress("...");

        // 6. Database me save karo
        Attendance savedAttendance = attendanceRepository.save(attendance);

        // 7. Entity ko DTO mein map karke return karo
        return mapToDto(savedAttendance);
    }



    @Override
    public AttendanceDto checkOut(Long userId) {

        //  User fetch karo
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        //  Aaj ki date lo
        LocalDate today = LocalDate.now();

        //  Aaj ka attendance record find karo
        Attendance attendance = attendanceRepository
                .findByUserAndAttendanceDate(user, today)
                .orElseThrow(() -> new RuntimeException("Check-in not found for today!"));

        //  Check karo already checkout hua ya nahi
        if (attendance.getCheckOutTime() != null) {
            throw new RuntimeException("Already checked out!");
        }

        //  Checkout time set karo
        LocalDateTime checkOutTime = LocalDateTime.now();
        attendance.setCheckOutTime(checkOutTime);

        // Check-in se checkout tak total time nikalo
        LocalDateTime checkInTime = attendance.getCheckInTime();
        Duration duration = Duration.between(checkInTime, checkOutTime);

        long totalMinutes = duration.toMinutes(); // total working minutes

        // Break time minus karo (abhi hardcoded, baad me DB se aayega)
        long breakMinutes = 0;
        long finalMinutes = totalMinutes - breakMinutes;

        // Safety: negative value na ho
        if (finalMinutes < 0) {
            finalMinutes = 0;
        }

        //  Final minutes save karo
        attendance.setTotalWorkingMinutes(finalMinutes);

        //  Status check (minutes based - BEST PRACTICE)
        // hours = 240 minutes
        if (finalMinutes < 480) {
            attendance.setStatus("HALF_DAY");
        } else {
            attendance.setStatus("PRESENT"); // optional
        }

        //  Save karo
        Attendance updatedAttendance = attendanceRepository.save(attendance);

        //  DTO return karo
        return mapToDto(updatedAttendance);
    }




    @Override
    public List<AttendanceDto> getAllAttendance() {
        return attendanceRepository.findAllByOrderByAttendanceDateDesc()
                .stream().map(this::mapToDto).toList();
    }


    @Override
    public List<AttendanceDto> getAttendanceByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return attendanceRepository.findByUserOrderByAttendanceDateDesc(user)
                .stream().map(this::mapToDto).toList();
    }


    @Override
    public AttendanceDto getById(Long id) {
        return attendanceRepository.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Attendance not found"));
    }



//    Update:

    @Override
    public AttendanceDto updateAttendance(Long id, AttendanceDto dto, boolean isAdmin) {

        // 1. Existing record fetch karo
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attendance not found with id: " + id));

        // 🔥 OLD values (SAVE BEFORE UPDATE)
        String oldRemark = attendance.getRemarks();



//      Both can update
        attendance.setRemarks(dto.getRemarks());
//        Only Admin can update
        if (isAdmin) {
            // 2. Update fields (sirf editable fields)
            attendance.setCheckInTime(dto.getCheckInTime());
            attendance.setCheckOutTime(dto.getCheckOutTime());


            // --- Working Time Calculate ---
            if (dto.getCheckInTime() != null && dto.getCheckOutTime() != null) {
                long minutes = Duration.between(dto.getCheckInTime(), dto.getCheckOutTime()).toMinutes();
                attendance.setTotalWorkingMinutes(minutes);
            }

            // --- Status Update Logic ---
            if (attendance.getCheckInTime() != null) {

                LocalTime officeStartTime = LocalTime.of(10, 0);

                if (attendance.getCheckInTime().toLocalTime().isAfter(officeStartTime)) {
                    attendance.setStatus("LATE");
                } else {
                    attendance.setStatus("PRESENT");
                }

                // Half day logic (optional)
                if (attendance.getTotalWorkingMinutes() != null &&
                        attendance.getTotalWorkingMinutes() < 240) { // < 4 hours
                    attendance.setStatus("HALF_DAY");
                }
            }


        }
        //  Save
        Attendance updated = attendanceRepository.save(attendance);

        User employee = updated.getUser();

        // EMPLOYEE → (Admin updated time)
        if (isAdmin && (dto.getCheckInTime() != null || dto.getCheckOutTime() != null)) {

            notificationService.send(
                    employee.getUsername(),
                    "Attendance Updated",
                    "Your check-in/out time has been updated by admin.",
                    "ATTENDANCE",
                    "/attendance/view/" + updated.getId()
            );
        }

        // ADMIN → (Employee updated remark)
        if (!isAdmin && dto.getRemarks() != null && !dto.getRemarks().equals(oldRemark)) {

            List<User> admins = userRepository.findByRole(Role.ADMIN);

            for (User admin : admins) {
                notificationService.send(
                        admin.getUsername(),
                        "Remark Updated",
                        employee.getName() + " updated remark: " + dto.getRemarks(),
                        "ATTENDANCE",
                        "/attendance/view/" + updated.getId()
                );
            }
        }

        // 4. Return DTO
        return mapToDto(updated);
    }



}



