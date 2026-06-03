package com.sakib.crm.repository;

import com.sakib.crm.entity.Project;
import com.sakib.crm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findAllByOrderByIdDesc();
//    List<Project> findByAssignedEmployeeIdOrderByIdDesc(User user);


}
