package com.sakib.crm.service.impl;

import com.sakib.crm.dto.ComplaintDto;
import com.sakib.crm.entity.Complaint;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.ComplaintRepository;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.ComplaintService;
import com.sakib.crm.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    @Autowired
    private NotificationService notificationService;

    public ComplaintDto mapToDto(Complaint c) {
        return ComplaintDto.builder()
                .id(c.getId())
                .employeeId(c.getEmployee() != null ? c.getEmployee().getId() : null)
                .employeeName(c.isAnonymous() ? "Anonymous" :
                        (c.getEmployee() != null ? c.getEmployee().getName() : "Unknown"))
                .title(c.getTitle())
                .description(c.getDescription())
                .category(c.getCategory())
                .priority(c.getPriority())
                .status(c.getStatus())
                .adminResponse(c.getAdminResponse())
                .anonymous(c.isAnonymous())
                .resolvedAt(c.getResolvedAt())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    @Override
    public void saveComplaint(ComplaintDto dto, String username) {
        User employee = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Complaint complaint = Complaint.builder()
                .employee(employee)
                .title(dto.getTitle())
                .description(dto.getDescription())
                .category(dto.getCategory())
                .priority(dto.getPriority())
                .anonymous(dto.isAnonymous())
                .status("PENDING")
                .build();

        complaintRepository.save(complaint);

        userRepository.findAllByRole(Role.ADMIN).forEach(admin ->
                notificationService.send(
                        admin.getUsername(),
                        "New Complaint",
                        (dto.isAnonymous() ? "Anonymous" : employee.getName())
                                + " ne complaint submit ki: " + dto.getTitle(),
                        "COMPLAINT",
                        "/complaint/all"
                )
        );


    }

    @Override
    public List<ComplaintDto> getAllComplaints() {
        return complaintRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::mapToDto).toList();
    }

    @Override
    public List<ComplaintDto> getMyComplaints(String username) {
        User employee = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return complaintRepository.findByEmployee_IdOrderByCreatedAtDesc(employee.getId())
                .stream().map(this::mapToDto).toList();
    }

    @Override
    public ComplaintDto getById(Long id) {
        return complaintRepository.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
    }

    @Override
    public void updateStatus(Long id, String status, String adminResponse) {
        Complaint c = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
        c.setStatus(status);
        if (adminResponse != null && !adminResponse.isBlank())
            c.setAdminResponse(adminResponse);
        if ("RESOLVED".equals(status))
            c.setResolvedAt(LocalDateTime.now());

        complaintRepository.save(c);
        // ── Employee ko notify karo (anonymous nahi hai toh)
        if (c.getEmployee() != null) {
            String msg = "Aapki complaint '" + c.getTitle() + "' ka status "
                    + status + " ho gaya.";
            if (adminResponse != null && !adminResponse.isBlank())
                msg += " Admin response: " + adminResponse;

            notificationService.send(
                    c.getEmployee().getUsername(),
                    "Complaint " + status,
                    msg,
                    "COMPLAINT",
                    "/complaint/my-complaints"
            );
        }

    }
}