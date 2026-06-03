package com.sakib.crm.repository;

import com.sakib.crm.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findAllByOrderByCreatedAtDesc();
    List<Complaint> findByEmployee_IdOrderByCreatedAtDesc(Long employeeId);
    long countByStatus(String status);

    List<Complaint> findTop5ByOrderByCreatedAtDesc();

    long countByEmployee_Username(String username);

    List<Complaint> findTop5ByEmployee_UsernameOrderByCreatedAtDesc(String username);
}