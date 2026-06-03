package com.sakib.crm.repository;

import com.sakib.crm.entity.Client;
import com.sakib.crm.entity.Lead;
import com.sakib.crm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {

    boolean existsByLead(Lead lead);

    List<Client> findAllByOrderByIdDesc();
    List<Client> findByAssignedEmployeeIdOrderByIdDesc(User user);


}
