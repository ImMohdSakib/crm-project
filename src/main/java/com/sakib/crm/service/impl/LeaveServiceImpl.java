package com.sakib.crm.service.impl;
import com.sakib.crm.dto.LeaveDto;
import com.sakib.crm.entity.Leave;
import com.sakib.crm.entity.Project;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.LeaveRepository;
import com.sakib.crm.repository.ProjectRepository;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.LeaveService;
import com.sakib.crm.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class LeaveServiceImpl implements LeaveService {
    @Autowired
    private LeaveRepository leaveRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private ImageService imageService;
    @Autowired
    private ProjectRepository projectRepository;

    public LeaveDto mapToDto(Leave leave) {
        return LeaveDto.builder()
                .id(leave.getId())
                .userId(leave.getUser().getId())
                .employeeName(leave.getUser().getName())

                .leaveType(leave.getLeaveType())
                .startDate(leave.getStartDate())
                .endDate(leave.getEndDate())
                .totalDays(leave.getTotalDays())

                .reason(leave.getReason())
                .status(leave.getStatus())

                .approvedById(leave.getApprovedBy() != null ? leave.getApprovedBy().getId() : null)
                .approvedByName(leave.getApprovedBy() != null ? leave.getApprovedBy().getName() : null)

                .approvedAt(leave.getApprovedAt())

                .rejectionReason(leave.getRejectionReason())

                .isEmergency(leave.getIsEmergency())
//                .isHalfDay(leave.getIsHalfDay())
//                .halfDayType(leave.getHalfDayType())

                .attachmentUrl(leave.getAttachmentUrl())

                .contactNumber(leave.getContactNumber())
                .alternateContact(leave.getAlternateContact())

                // ID Mapping
                .handoverProjectId(leave.getHandoverToProjectId() != null ? leave.getHandoverToProjectId().getId() : null)
                .handoverEmployeeId(leave.getHandoverEmployeeId() != null ? leave.getHandoverEmployeeId().getId() : null)

                .handoverToProjectName(leave.getHandoverToProjectId() != null ? leave.getHandoverToProjectId().getProject_name() : null)
                .handoverEmployeeName(leave.getHandoverEmployeeId() != null ? leave.getHandoverEmployeeId().getName() : null)

//                Ye List par ye dikhane ke liye hai ki handover kis employee ko kiya ja rha hai...
                .handoverUsername(
                leave.getHandoverEmployeeId() != null
                        ? leave.getHandoverEmployeeId().getUsername()
                        : null
                )

                .workNotes(leave.getWorkNotes())
                .adminRemarks(leave.getAdminRemarks())

                .priority(leave.getPriority())
                .leaveLocation(leave.getLeaveLocation())

                .createdAt(leave.getCreatedAt())
                .updatedAt(leave.getUpdatedAt())

                .build();
    }



    // ➤ APPLY LEAVE
    @Override
    public LeaveDto applyLeave(LeaveDto dto, String username, List<MultipartFile> files){

        User user = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Leave leave = new Leave();

        leave.setUser(user);
        leave.setStartDate(dto.getStartDate());
        leave.setEndDate(dto.getEndDate());
        leave.setReason(dto.getReason());

        // 🔥 Total Days Calculate
        if (dto.getStartDate() != null && dto.getEndDate() != null) {
            long days = Duration.between(
                    dto.getStartDate().atStartOfDay(),
                    dto.getEndDate().atStartOfDay()
            ).toDays() + 1;

            leave.setTotalDays(days);
        }

        // Default values
        leave.setStatus("PENDING");
        leave.setIsEmergency(dto.getIsEmergency());
//        leave.setIsHalfDay(dto.getIsHalfDay());
//        leave.setHalfDayType(dto.getHalfDayType());
        leave.setLeaveType(dto.getLeaveType());

        leave.setContactNumber(dto.getContactNumber());
        leave.setAlternateContact(dto.getAlternateContact());

        leave.setWorkNotes(dto.getWorkNotes());

//        Employee handover
        if (dto.getHandoverEmployeeId() != null) {

            User handoverUser = userRepository.findById(dto.getHandoverEmployeeId())
                    .orElseThrow(() -> new RuntimeException("Employee not found"));

            leave.setHandoverEmployeeId(handoverUser);
        }

//      Project handover
        //  Project set
        if (dto.getHandoverProjectId() != null) {

            Project projectId = projectRepository.findById(dto.getHandoverProjectId())
                    .orElseThrow(() -> new RuntimeException("Project not found"));

            leave.setHandoverToProjectId(projectId);
        }


        leave.setPriority(dto.getPriority());
        leave.setLeaveLocation(dto.getLeaveLocation());

//      File Handle
        if (files != null && !files.isEmpty()) {
            List<String> fileNames = new ArrayList<>();

            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    try {
                        String saved = imageService.saveAssignmentFile(file); // reuse kar sakta hai
                        fileNames.add(saved);
                    } catch (IOException e) {
                        throw new RuntimeException("File upload failed: " + e.getMessage());
                    }
                }
            }

            leave.setAttachmentUrl(String.join(",", fileNames)); // DB me save
        }

        Leave saved = leaveRepository.save(leave);

        //  Admin ko notification
        List<User> admins = userRepository.findAllByRole(Role.ADMIN);

        for (User admin : admins) {
            notificationService.send(
                    admin.getUsername(),
                    "New Leave Request",
                    user.getName() + " applied for leave",
                    "LEAVE",
                    "/leave/view/" + saved.getId()
            );
        }

        return mapToDto(saved);
    }

    // ➤ LISTING
    @Override
    public List<LeaveDto> getAllLeaves() {

        return leaveRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::mapToDto)
                .toList();
    }
    @Override
    public List<LeaveDto> getLeavesByUser(String username) {

        return leaveRepository.findByUserUsernameOrderByIdDesc(username)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    // ➤ GET BY ID
    @Override
    public LeaveDto getLeaveById(Long id) {

        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        return mapToDto(leave);
    }



    // ➤ UPDATE
    @Override
    public LeaveDto updateLeave(Long id, LeaveDto dto, String loggedInUsername, boolean isAdmin) {

        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        User user = userRepository.findByUsernameOrderByIdDesc(loggedInUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        //  OLD VALUES (notification ke liye)
        String oldStatus = leave.getStatus();
        LocalDate oldStartDate = leave.getStartDate();
        LocalDate oldEndDate = leave.getEndDate();

        // =========================
        //  COMMON (Both can update)
        // =========================
        leave.setReason(dto.getReason());
        leave.setStartDate(dto.getStartDate());
        leave.setEndDate(dto.getEndDate());
        leave.setContactNumber(dto.getContactNumber());
        leave.setAlternateContact(dto.getAlternateContact());
        leave.setWorkNotes(dto.getWorkNotes());
        leave.setLeaveLocation(dto.getLeaveLocation());
        leave.setLeaveType(dto.getLeaveType());

        // =========================
        //  Handover Employee
        // =========================
        if (dto.getHandoverEmployeeId() != null) {
            User handoverEmp = userRepository.findById(dto.getHandoverEmployeeId())
                    .orElse(null); // Agar ID galat ho to null set karo
            leave.setHandoverEmployeeId(handoverEmp);
        } else {
            leave.setHandoverEmployeeId(null); // Agar dropdown khali chhoda to null
        }


        //  Handover Project
        if (dto.getHandoverProjectId() != null) {
            Project handoverProj = projectRepository.findById(dto.getHandoverProjectId())
                    .orElse(null);
            leave.setHandoverToProjectId(handoverProj);
        } else {
            leave.setHandoverToProjectId(null);
        }

        // =========================
        //  ONLY ADMIN
        // =========================
        if (isAdmin) {

            leave.setLeaveType(dto.getLeaveType());
            leave.setStatus(dto.getStatus());
            leave.setAdminRemarks(dto.getAdminRemarks());

            leave.setApprovedAt(LocalDateTime.now());
            leave.setApprovedBy(user);
        }

        // =========================
        //  TOTAL DAYS CALCULATE
        // =========================
        if (leave.getStartDate() != null && leave.getEndDate() != null) {
            long days = Duration.between(
                    leave.getStartDate().atStartOfDay(),
                    leave.getEndDate().atStartOfDay()
            ).toDays() + 1;

            leave.setTotalDays(days);
        }

        leaveRepository.save(leave);

        // =========================
        //  NOTIFICATIONS
        // =========================

        //  Employee updated leave → Admin ko notify
        if (!isAdmin) {

            List<User> admins = userRepository.findAllByRole(Role.ADMIN);

            for (User admin : admins) {
                notificationService.send(
                        admin.getUsername(),
                        "Leave Updated",
                        loggedInUsername + " updated their leave",
                        "LEAVE",
                        "/leave/view/" + leave.getId()
                );
            }
        }

        //  Status change → Employee ko notify
        if (isAdmin && oldStatus != null && !oldStatus.equals(dto.getStatus())) {

            notificationService.send(
                    leave.getUser().getUsername(),
                    "Leave Status Updated",
                    "Your leave has been " + dto.getStatus(),
                    "LEAVE",
                    "/leave/view/" + leave.getId()
            );
        }

        //  Date change → Employee ko notify
        if (isAdmin && (
                !oldStartDate.equals(dto.getStartDate()) ||
                        !oldEndDate.equals(dto.getEndDate())
        )) {

            notificationService.send(
                    leave.getUser().getUsername(),
                    "Leave Dates Updated",
                    "Your leave dates have been updated",
                    "LEAVE",
                    "/leave/view/" + leave.getId()
            );
        }

        return mapToDto(leave);
    }


    @Override
    public LeaveDto approveLeave(Long id, String username) {

        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        User admin = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 🔥 Already approved/rejected check
        if ("APPROVED".equals(leave.getStatus())) {
            throw new RuntimeException("Leave already approved!");
        }

        if ("REJECTED".equals(leave.getStatus())) {
            throw new RuntimeException("Leave already rejected!");
        }

        // 🔥 Approve logic
        leave.setStatus("APPROVED");
        leave.setApprovedAt(LocalDateTime.now());
        leave.setApprovedBy(admin);

        Leave updated = leaveRepository.save(leave);

        // 🔔 Notification to Employee
        User employee = leave.getUser();

        notificationService.send(
                employee.getUsername(),
                "Leave Approved",
                "Your leave from " + leave.getStartDate() + " to " + leave.getEndDate() + " has been approved.",
                "LEAVE",
                "/leave/view/" + leave.getId()
        );



        //  NEW: Notification to Handover Employee (Jise kaam saambhalna hai)
        // Pehle check karo ki koi handover employee assign hai ya nahi
        if (leave.getHandoverEmployeeId() != null) {

            User handoverEmployee = leave.getHandoverEmployeeId();
            // (Assumption: leave.getHandoverEmployeeId() returns User object, agar Long return karta hai to repository se fetch karna padega)

            notificationService.send(
                    handoverEmployee.getUsername(),
                    "Work Handover Assigned",
                    "You have been assigned work handover for " + employee.getName() + "'s leave.",
                    "HANDOVER",
                    "/project/view/" + leave.getId()
            );
        }

        return mapToDto(updated);
    }


    @Override
    public void rejectLeave(Long id, LeaveDto dto, String username) {

        // 1. Leave fetch
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        // 2. Admin fetch
        User admin = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        // 3. OLD STATUS (optional check)
//        String oldStatus = leave.getStatus();

        leave.setStatus("REJECTED");

        leave.setRejectionReason(dto.getRejectionReason());
        leave.setAdminRemarks(dto.getAdminRemarks());

        // Approval info (important)
        leave.setApprovedBy(admin);
        leave.setApprovedAt(LocalDateTime.now());

        leaveRepository.save(leave);

        //  Notification (Employee ko)
        User employee = leave.getUser();

        notificationService.send(
                employee.getUsername(),
                "Leave Rejected",
                "Your leave from " + leave.getStartDate() + " to " + leave.getEndDate() + " was rejected.",
                "LEAVE",
                "/leave/view/" + leave.getId()
        );
    }






}
