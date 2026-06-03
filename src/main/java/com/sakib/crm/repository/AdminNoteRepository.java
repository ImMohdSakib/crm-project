package com.sakib.crm.repository;

import com.sakib.crm.entity.AdminNote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdminNoteRepository extends JpaRepository<AdminNote, Long> {
    List<AdminNote> findByAssignment_IdOrderByCreatedAtDesc(Long assignmentId);

    // 1. Conversation ke liye (Ascending/Simple)
    List<AdminNote> findByAssignmentId(Long assignmentId);

    void deleteByAssignmentId(Long assignmentId);
}