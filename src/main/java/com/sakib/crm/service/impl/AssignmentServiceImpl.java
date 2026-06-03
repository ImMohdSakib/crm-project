package com.sakib.crm.service.impl;

import com.sakib.crm.dto.AdminNoteDto;
import com.sakib.crm.dto.AssignmentDto;
import com.sakib.crm.dto.ClientDto;
import com.sakib.crm.dto.EmployeeNoteDto;
import com.sakib.crm.entity.*;
import com.sakib.crm.repository.*;
import com.sakib.crm.service.AssignmentService;
import com.sakib.crm.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {
    @Autowired
    AssignmentRepository assignmentRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    ProjectRepository projectRepository;
    @Autowired
    private ImageService imageService;

    @Autowired
    private AdminNoteRepository adminNoteRepository;
    @Autowired
    private EmployeeNoteRepository employeeNoteRepository;
    @Autowired
    private NotificationService notificationService;


    public AssignmentDto mapToDto(Assignment assignment) {

        AssignmentDto dto = new AssignmentDto();

        dto.setId(assignment.getId());
//        dto.setProjectId(assignment.getProjectId());
        dto.setTaskDescription(assignment.getTaskDescription());
        dto.setStatus(assignment.getStatus());
        dto.setDeadline(assignment.getDeadline());
//        dto.setActive(assignment.isActive());
        dto.setStartFrom(assignment.getStartFrom());
        dto.setPriority(assignment.getPriority());

        dto.setAcceptedAt(assignment.getAcceptedAt());
        dto.setProgress(assignment.getProgress());
        dto.setIsAccepted(assignment.getIsAccepted());

        dto.setProjectUrl(assignment.getProjectUrl());
        dto.setProjectAttachments(assignment.getProjectAttachments());
        dto.setCreatedBy(assignment.getCreatedBy());
        dto.setCreatedAt(assignment.getCreatedAt());
        dto.setAttachments(assignment.getAttachments()); // ← yeh add karo



//      assignedEmployeeId bhi set karo — edit form ke liye zaroori hai
        if (assignment.getAssignedEmployeeId() != null) {
            dto.setAssignedEmployeeId(assignment.getAssignedEmployeeId().getId());
            dto.setEmployeeName(assignment.getAssignedEmployeeId().getName());
        }

//      Safe null check
        if (assignment.getAssignedEmployeeId() != null) {
            dto.setEmployeeName(assignment.getAssignedEmployeeId().getName());
        }

        if (assignment.getProjectId() != null) {
            dto.setProjectId(assignment.getProjectId().getId()); // ← yeh bhi missing tha
            dto.setProjectName(assignment.getProjectId().getProject_name());
        }

        return dto;
    }
    
    @Override
    public List<AssignmentDto> getAllAssignment() {
        return assignmentRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::mapToDto)
                .toList();
    }


    @Override
    public List<AssignmentDto> getAssignmentByEmployee(String username) {
        User user = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return assignmentRepository.findByAssignedEmployeeIdOrderByIdDesc(user)
                .stream()
                .map(this::mapToDto)
                .toList();

    }


    @Override
    public void saveAssignment(AssignmentDto dto, String username, List<MultipartFile> files) {

        // ✅ Logged-in user fetch karo
        User loggedUser = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));


        User employee = userRepository.findById(dto.getAssignedEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));

        Assignment assignment = Assignment.builder()   // Lombok @Builder use kar rahe ho to better
                .taskDescription(dto.getTaskDescription())
                .status(dto.getStatus() != null ? dto.getStatus() : "PENDING")
                .priority(dto.getPriority() != null ? dto.getPriority() : "MEDIUM")
                .deadline(dto.getDeadline())
                .startFrom(dto.getStartFrom())
                .progress(dto.getProgress() != null ? dto.getProgress() : 0)
                .attachments(dto.getAttachments())
                .projectUrl(dto.getProjectUrl())
                .projectAttachments(dto.getProjectAttachments())
                .isAccepted(dto.getIsAccepted())
                .assignedEmployeeId(employee)  // ← Yeh fix karo
                .projectId(project)
                .createdBy(loggedUser.getName())
                .build();



        if (dto.getAcceptedAt() != null) {
            assignment.setAcceptedAt(dto.getAcceptedAt());
        }

        // Files handle karo
        if (files != null && !files.isEmpty()) {
            List<String> fileNames = new ArrayList<>();
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    try {
                        String saved = imageService.saveAssignmentFile(file);
                        fileNames.add(saved);
                    } catch (IOException e) {
                        throw new RuntimeException("File upload failed: " + e.getMessage());
                    }
                }
            }
            assignment.setAttachments(String.join(",", fileNames));
        }
        
        assignmentRepository.save(assignment);


        notificationService.send(
                employee.getUsername(),
                "New Assignment",
                username + " has given you a new assignment: " + assignment.getProjectId().getProject_name(),
                "ASSIGNMENT",
                "/assignment/view/" + assignment.getId()
        );
    }



    @Override
    public AssignmentDto getAssignmentById(Long id) {

        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        return mapToDto(assignment);
    }


    @Override
    public void updateAssignmentWithFiles(AssignmentDto dto, String loggedInUsername, boolean isAdmin, List<MultipartFile> files) {

        Assignment assignment = assignmentRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Assignment not found with id: " + dto.getId()));

        //  OLD VALUES - ye notifiction me use krne ke liye hai
            int oldProgress = assignment.getProgress();
            String oldStatus = assignment.getStatus();

        // 1. Update Basic Info
        if (dto.getProgress() != null) {
            assignment.setProgress(dto.getProgress());
        }

        if (dto.getStatus() != null) {
            assignment.setStatus(dto.getStatus());
        }

        if (dto.getProjectUrl() != null) {
            assignment.setProjectUrl(dto.getProjectUrl());
        }

        if (isAdmin) {
            // ... (Your existing Admin update logic: Priority, Deadline, etc.)
            if (dto.getTaskDescription() != null) {
                assignment.setTaskDescription(dto.getTaskDescription());
            }
            if (dto.getPriority() != null) {
                assignment.setPriority(dto.getPriority());
            }
            if (dto.getDeadline() != null) {
                assignment.setDeadline(dto.getDeadline());
            }
            if (dto.getStartFrom() != null) {
                assignment.setStartFrom(dto.getStartFrom());
            }
            if (dto.getIsAccepted() != null) {
                assignment.setIsAccepted(dto.getIsAccepted());
            }

            // Handle Employee update
            if (dto.getAssignedEmployeeId() != null) {
                User employee = userRepository.findById(dto.getAssignedEmployeeId())
                        .orElseThrow(() -> new RuntimeException("Employee not found"));
                assignment.setAssignedEmployeeId(employee);
            }


            // --- ATTACHMENT LOGIC START ---

// OLD ATTACHMENTS
            String oldAttachments = assignment.getAttachments();

// KEPT ATTACHMENTS
            String keptFiles = dto.getAttachments();


// CONVERT OLD FILES
            List<String> oldFiles = oldAttachments != null && !oldAttachments.isEmpty()
                    ? new ArrayList<>(Arrays.asList(oldAttachments.split(",")))
                    : new ArrayList<>();


// CONVERT KEPT FILES
            List<String> keptFileList = keptFiles != null && !keptFiles.isEmpty()
                    ? new ArrayList<>(Arrays.asList(keptFiles.split(",")))
                    : new ArrayList<>();


// FIND DELETED FILES
            List<String> deletedFiles = new ArrayList<>(oldFiles);

            deletedFiles.removeAll(keptFileList);


// DELETE FILES FROM uploads/assignments FOLDER
            for (String filePath : deletedFiles) {

                try {

                    // REMOVE STARTING /
                    String cleanPath = filePath.startsWith("/")
                            ? filePath.substring(1)
                            : filePath;

                    // FINAL FILE PATH
                    Path path = Paths.get(cleanPath);

                    System.out.println("Trying to delete: " + path.toAbsolutePath());

                    boolean deleted = Files.deleteIfExists(path);

                    System.out.println("Deleted Successfully? " + deleted);

                } catch (IOException e) {

                    e.printStackTrace();
                }
            }


// HANDLE NEW FILES
            List<String> newlySavedFiles = new ArrayList<>();

            if (files != null && !files.isEmpty()) {

                for (MultipartFile file : files) {

                    if (!file.isEmpty()) {

                        try {

                            String savedPath = imageService.saveAssignmentFile(file);

                            newlySavedFiles.add(savedPath);

                        } catch (IOException e) {

                            throw new RuntimeException("File upload failed: " + e.getMessage());
                        }
                    }
                }
            }


// MERGE KEPT + NEW FILES
            String finalAttachments = "";

            if (keptFiles != null && !keptFiles.isEmpty()) {

                finalAttachments = keptFiles;

                if (!newlySavedFiles.isEmpty()) {

                    finalAttachments += "," + String.join(",", newlySavedFiles);
                }

            } else {

                finalAttachments = String.join(",", newlySavedFiles);
            }


// SAVE FINAL ATTACHMENTS
            assignment.setAttachments(finalAttachments);

// --- ATTACHMENT LOGIC END ---




        }

        assignmentRepository.save(assignment);

//      Notifications

            //  Progress change
            if (oldProgress != dto.getProgress()) {

                List<User> admins = userRepository.findAllByRole(Role.ADMIN);

                for (User admin : admins) {
                    notificationService.send(
                            admin.getUsername(),
                            "Progress Updated",
                             loggedInUsername + " - has updated assignment progress to " + dto.getProgress() + "%",
                            "ASSIGNMENT",
                            "/assignment/view/" + assignment.getId()
                    );
                }
            }

            // Status change
            if (oldStatus != null && !oldStatus.equals(dto.getStatus())) {

                List<User> admins = userRepository.findAllByRole(Role.ADMIN);

                for (User admin : admins) {
                    notificationService.send(
                            admin.getUsername(),
                            "Status Updated",
                              loggedInUsername + " - changed status to " + dto.getStatus(),
                            "ASSIGNMENT",
                            "/assignment/view/" + assignment.getId()
                    );
                }
            }


    }



//    For employee Notes, from admin:
    @Override
    public void saveAdminNote(AdminNoteDto dto, String username) {
        Assignment assignment = assignmentRepository.findById(dto.getAssignmentId())
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        AdminNote note = AdminNote.builder()
                .assignment(assignment)
                .note(dto.getNote())
                .createdBy(username)
                .build();

        adminNoteRepository.save(note);

        // 🔥 Admin ne note add kiya → Employee ko notify
        User employee = assignment.getAssignedEmployeeId();

        notificationService.send(
                employee.getUsername(),
                "New Admin Note",
                  " " + note.getNote(),
                "ASSIGNMENT",
                "/assignment/view/" + assignment.getId()
        );
    }


    @Override
    public List<AdminNoteDto> getNotesByAssignmentId(Long assignmentId) {
        return adminNoteRepository.findByAssignment_IdOrderByCreatedAtDesc(assignmentId)
                .stream()
                .map(n -> AdminNoteDto.builder()
                        .id(n.getId())
                        .assignmentId(n.getAssignment().getId())
                        .note(n.getNote())
                        .createdBy(n.getCreatedBy())
                        .createdAt(n.getCreatedAt())
                        .build())
                .toList();
    }



//    For admin notes, from employee:
    @Override
    public void saveEmployeeNote(EmployeeNoteDto dto, String username) {
        Assignment assignment = assignmentRepository.findById(dto.getAssignmentId())
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        EmployeeNote note = EmployeeNote.builder()
                .assignment(assignment)
                .note(dto.getNote())
                .createdBy(username)
                .build();

        employeeNoteRepository.save(note);


        // 🔥 Notification Logic (Employee → Admins)
        List<User> admins = userRepository.findAllByRole(Role.ADMIN);

        for (User admin : admins) {
            notificationService.send(
                    admin.getUsername(),
                    "Employee Update",
                    " " + note.getNote(),
                    "ASSIGNMENT",
                    "/assignment/view/" + assignment.getId()
            );
        }


    }


    @Override
    public List<EmployeeNoteDto> getEmployeeNotesByAssignmentId(Long assignmentId) {
        return employeeNoteRepository.findByAssignment_IdOrderByCreatedAtDesc(assignmentId)
                .stream()
                .map(n -> EmployeeNoteDto.builder()
                        .id(n.getId())
                        .assignmentId(n.getAssignment().getId())
                        .note(n.getNote())
                        .createdBy(n.getCreatedBy())
                        .createdAt(n.getCreatedAt())
                        .build())
                .toList();
    }


    @Override
    public List<EmployeeNoteDto> getAllEmployeeNotes() {
        return employeeNoteRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(n -> EmployeeNoteDto.builder()
                        .id(n.getId())
                        .assignmentId(n.getAssignment().getId())
                        .note(n.getNote())
                        .createdBy(n.getCreatedBy())
                        .createdAt(n.getCreatedAt())
                        .assignmentTask(n.getAssignment().getTaskDescription())
//                        .projectName(n.getAssignment().getProjectId().getProject_name())
//                        Agar kisi project ki id null hogi to error nahi aayega...
                        .projectName(
                                n.getAssignment().getProjectId() != null
                                        ? n.getAssignment().getProjectId().getProject_name()
                                        : "No Project"
                        )
                        .assignmentStatus(n.getAssignment().getStatus())
                        .priority(n.getAssignment().getPriority())
                        .employeeName(n.getAssignment().getAssignedEmployeeId() != null
                                ? n.getAssignment().getAssignedEmployeeId().getName()
                                : n.getCreatedBy())
                        .build())
                .toList();
    }


    @Override
    public void updateStatus(Long id, String status) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lead not found"));

        assignment.setStatus(status);
        assignmentRepository.save(assignment);
    }



//    This is for nearest deadline in header....
    @Override
    public Assignment getNearestDeadlineForUser(User user) {

        Date today = new Date();


        // ADMIN → sabka nearest deadline
        if (user.getRole().name().equalsIgnoreCase("ADMIN")) {

            return assignmentRepository
                    .findTopByDeadlineAfterOrderByDeadlineAsc(today);
        }

        // EMPLOYEE → sirf assigned projects
        return assignmentRepository
                .findTopByAssignedEmployeeIdAndDeadlineAfterOrderByDeadlineAsc(
                        user,
                        today
                );
    }



    @Override
    @Transactional
    public void deleteAssignment(Long assignmentId) {

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));



        // =========================================
        // DELETE ATTACHMENT FILES FROM FOLDER
        // =========================================

        String attachments = assignment.getAttachments();

        if (attachments != null && !attachments.isEmpty()) {

            List<String> filePaths = Arrays.asList(attachments.split(","));

            for (String filePath : filePaths) {

                try {

                    if (filePath == null || filePath.trim().isEmpty()) {
                        continue;
                    }

                    // REMOVE STARTING "/"
                    String cleanPath = filePath.startsWith("/")
                            ? filePath.substring(1)
                            : filePath;

                    // FINAL PATH
                    Path path = Paths.get(cleanPath);

                    System.out.println("Trying to delete file: "
                            + path.toAbsolutePath());

                    boolean deleted = Files.deleteIfExists(path);

                    System.out.println("File deleted successfully? "
                            + deleted);

                } catch (IOException e) {

                    e.printStackTrace();
                }
            }
        }



        // =========================================
        // DELETE ADMIN CONVERSATION
        // =========================================

        adminNoteRepository.deleteByAssignmentId(assignmentId);



        // =========================================
        // DELETE EMPLOYEE CONVERSATION
        // =========================================

        employeeNoteRepository.deleteByAssignmentId(assignmentId);



        // =========================================
        // DELETE ASSIGNMENT
        // =========================================

        assignmentRepository.delete(assignment);

    }

}
