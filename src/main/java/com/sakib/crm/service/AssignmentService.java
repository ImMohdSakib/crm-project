package com.sakib.crm.service;

import com.sakib.crm.dto.AdminNoteDto;
import com.sakib.crm.dto.AssignmentDto;
import com.sakib.crm.dto.ClientDto;
import com.sakib.crm.dto.EmployeeNoteDto;
import com.sakib.crm.entity.Assignment;
import com.sakib.crm.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AssignmentService {
    AssignmentDto mapToDto(Assignment assignment);

    List<AssignmentDto> getAllAssignment();
    List<AssignmentDto> getAssignmentByEmployee(String username);
    void saveAssignment(AssignmentDto dto, String username, List<MultipartFile> files);
    AssignmentDto getAssignmentById(Long id);
//    void updateAssignment(AssignmentDto dto, String username, boolean isAdmin);
void updateAssignmentWithFiles(AssignmentDto dto, String loggedInUsername, boolean isAdmin, List<MultipartFile> files);
//    void saveNotes(AssignmentDto dto, String loggedInUsername, boolean isAdmin);

//    For employee notes, from admin:
void saveAdminNote(AdminNoteDto dto, String username);
    List<AdminNoteDto> getNotesByAssignmentId(Long assignmentId);

//    For employee notes, from employee:
void saveEmployeeNote(EmployeeNoteDto dto, String username);
    List<EmployeeNoteDto> getEmployeeNotesByAssignmentId(Long assignmentId);
    List<EmployeeNoteDto> getAllEmployeeNotes();


    void updateStatus(Long id, String status);


//    This is for nearest deadline in header....
Assignment getNearestDeadlineForUser(User user);

    void deleteAssignment(Long assignmentId);

}
