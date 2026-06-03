package com.sakib.crm.repository;

import com.sakib.crm.entity.Lead;
import com.sakib.crm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadRepository extends JpaRepository<Lead, Long> {
    List<Lead> findAllByOrderByIdDesc();
//    List<Lead> findByAssignedEmployeeOrderByIdDesc(User user);
List<Lead> findByAssignedEmployeeIdOrderByIdDesc(User user);
    long countByFollowupStatus(String followupStatus);

    List<Lead> findTop5ByOrderByCreatedAtDesc();


}
