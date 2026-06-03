package com.sakib.crm.service;

import com.sakib.crm.dto.AttendanceDto;
import com.sakib.crm.entity.Attendance;

import java.util.List;

public interface AttendanceService {
    // Employee check-in karne ke liye method
    // Input: User ki ID
    // Output: Saved Attendance ka DTO (with generated ID and time)
    AttendanceDto checkIn(Long userId, String ipAddress, Double latitude, Double longitude);
    AttendanceDto checkOut(Long userId);
    AttendanceDto mapToDto(Attendance attendance);

    List<AttendanceDto> getAllAttendance();
    List<AttendanceDto> getAttendanceByUser(Long userId);
    AttendanceDto getById(Long id);


    AttendanceDto updateAttendance(Long id, AttendanceDto dto, boolean isAdmin);


}
