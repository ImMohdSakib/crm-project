package com.sakib.crm.service;

import com.sakib.crm.dto.LeaveDto;
import com.sakib.crm.dto.PayrollDto;
import com.sakib.crm.entity.Leave;
import com.sakib.crm.entity.Payroll;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface LeaveService {

    // ➤ Add Leave
    LeaveDto applyLeave(LeaveDto dto, String username, List<MultipartFile> files);

    // ➤ Get All Leaves (Listing)
    List<LeaveDto> getAllLeaves();

    // ➤ Get Leave By Id
    LeaveDto getLeaveById(Long id);

    // ➤ Update Leave
    LeaveDto updateLeave(Long id, LeaveDto dto, String loggedInUsername, boolean isAdmin);

    // ➤ Delete Leave
//    void deleteLeave(Long id);

    List<LeaveDto> getLeavesByUser(String username);

    void rejectLeave(Long id, LeaveDto dto, String username);

    LeaveDto approveLeave(Long id, String username);
    LeaveDto mapToDto(Leave p);


}
