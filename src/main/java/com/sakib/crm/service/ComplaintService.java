package com.sakib.crm.service;

import com.sakib.crm.dto.AssignmentDto;
import com.sakib.crm.dto.ComplaintDto;
import com.sakib.crm.entity.Assignment;
import com.sakib.crm.entity.Complaint;

import java.util.List;

public interface ComplaintService {
    ComplaintDto mapToDto(Complaint c);
    void saveComplaint(ComplaintDto dto, String username);
    List<ComplaintDto> getAllComplaints();
    List<ComplaintDto> getMyComplaints(String username);
    ComplaintDto getById(Long id);
    void updateStatus(Long id, String status, String adminResponse);
}