package com.sakib.crm.repository;

import com.sakib.crm.entity.Assignment;
import com.sakib.crm.entity.EmployeeNote;
import com.sakib.crm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findAllByOrderByIdDesc();
    List<Assignment> findByAssignedEmployeeIdOrderByIdDesc(User user);
List<Assignment> findByAssignedEmployeeIdOrderByCreatedAtDesc(User user);
    long countByStatus(String status);
    List<Assignment> findTop5ByOrderByCreatedAtDesc();


//    These are for nearest deadline in header
Assignment findTopByDeadlineAfterOrderByDeadlineAsc(Date deadline);

    Assignment findTopByAssignedEmployeeIdAndDeadlineAfterOrderByDeadlineAsc(
            User assignedEmployeeId,
            Date deadline
    );


}
