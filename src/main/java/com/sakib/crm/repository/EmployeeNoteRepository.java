package com.sakib.crm.repository;

import com.sakib.crm.entity.EmployeeNote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeNoteRepository extends JpaRepository<EmployeeNote, Long> {
    List<EmployeeNote> findByAssignment_IdOrderByCreatedAtDesc(Long assignmentId);
    List<EmployeeNote> findAllByOrderByCreatedAtDesc();

    // 1. Conversation ke liye
    List<EmployeeNote> findByAssignmentId(Long assignmentId);

    void deleteByAssignmentId(Long assignmentId);
}