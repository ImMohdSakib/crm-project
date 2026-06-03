package com.sakib.crm.controller;

import com.sakib.crm.dto.AttendanceDto;
import com.sakib.crm.entity.Attendance;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.AttendanceRepository;
import com.sakib.crm.service.AttendanceService;
import com.sakib.crm.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/attendance")
@RequiredArgsConstructor
public class AttendaceController {

    @Autowired
    private AttendanceService attendanceService;
    @Autowired
    private UserService userService;
    @Autowired
    private AttendanceRepository attendanceRepository;

    // Ye page dikhane ke liye (agar tu chahta hai ki employee is page pe aaye)
    @GetMapping("/mark")
    public String showAttendancePage(Model model, Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        model.addAttribute("user", user);

        // Check if already checked in today
        LocalDate today = LocalDate.now();
        Optional<Attendance> todayAttendance = attendanceRepository.findByUserAndAttendanceDate(user, today);

        // Agar record hai toh bhej do (Frontend ko batane ke liye ki wo already logged in hai)
        if(todayAttendance.isPresent()) {
            AttendanceDto dto = attendanceService.mapToDto(todayAttendance.get());
            model.addAttribute("todayRecord", dto);
        } else {

            model.addAttribute("todayRecord", null);
        }

        return "attendance/mark-attendance";
    }


    // Helper method to get Real IP (Handles Proxy/Local both)
    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");

        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr(); // Direct connection
        }

        // Agar multiple IPs aaye (comma separated), toh pehli lo
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        return ip;
    }




    // Ye Ajax wala method hai
    @PostMapping("/check-in")
    @ResponseBody // Ye crucial hai: ye return JSON data, not a View/HTML page
    public ResponseEntity<?> checkInAttendance(
            Authentication auth,
            HttpServletRequest request,
            @RequestBody AttendanceDto dto) {

        try {
            // 1. Logged in user ko pakdo
            User loggedInUser = userService.findByUsername(auth.getName());

            // 1. Client ka IP Address fetch karo (Smart way)
            String ipAddress = getClientIpAddress(request);


            // 2. Service method ko IP ke saath call karo
//            AttendanceDto savedAttendance = attendanceService.checkIn(loggedInUser.getId(), ipAddress);
            AttendanceDto savedAttendance = attendanceService.checkIn(
                    loggedInUser.getId(),
                    ipAddress,
                    dto.getLatitude(),
                    dto.getLongitude()
            );
            // 3. Success response bhejo (JSON format mein)
            return ResponseEntity.ok(savedAttendance);

        } catch (Exception e) {
            // Agar error aaye (jaise "Already marked") toh error bhejo
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }



    @PostMapping("/check-out")
    @ResponseBody
    public ResponseEntity<?> checkOutAttendance(Authentication auth) {

        try {
            // Logged in user
            User loggedInUser = userService.findByUsername(auth.getName());

            // Service call
            AttendanceDto dto = attendanceService.checkOut(loggedInUser.getId());

            return ResponseEntity.ok(dto);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }



    // ── List page ──
    @GetMapping("/list")
    public String listPage(Model model, Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        model.addAttribute("admin", user);
        model.addAttribute("isAdmin", user.getRole() == Role.ADMIN);
        return "attendance/attendance-list";
    }

    // ── JSON data for DataTable ──
    // Admin: Full Data, Employee: Only Own
    @GetMapping("/list-data")
    @ResponseBody
    public List<AttendanceDto> listData(Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        if (user.getRole() == Role.ADMIN) {
            return attendanceService.getAllAttendance();
        } else {
            return attendanceService.getAttendanceByUser(user.getId());
        }
    }

    // ── View single attendance ──
    @GetMapping("/view/{id}")
    public String viewPage(@PathVariable Long id, Model model, Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        AttendanceDto dto = attendanceService.getById(id);

        // Security: employee sirf apna dekh sakta hai
        if (user.getRole() != Role.ADMIN && !dto.getUserId().equals(user.getId())) {
            return "redirect:/attendance/list";
        }

        model.addAttribute("admin", user);
        model.addAttribute("attendance", dto);
        model.addAttribute("isAdmin", user.getRole() == Role.ADMIN);
        return "attendance/attendance-view";
    }

//    Update

    // Edit page open
    @GetMapping("/edit/{id}")
    public String showEditPage(@PathVariable Long id, Model model) {

        AttendanceDto dto = attendanceService.getById(id); // ye method bana lena
        model.addAttribute("attendance", dto);

        return "attendance/attendance-edit"; // HTML page
    }

    // Form submit
    @PostMapping("/update/{id}")
    public String updateAttendance(
            @PathVariable Long id,
            @ModelAttribute("attendance") AttendanceDto dto,Authentication auth,
            RedirectAttributes redirectAttributes) {

        try {
            boolean isAdmin = auth.getAuthorities()
                    .stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            attendanceService.updateAttendance(id, dto, isAdmin);

            redirectAttributes.addFlashAttribute("success", "updated");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/attendance/list";
    }








}
