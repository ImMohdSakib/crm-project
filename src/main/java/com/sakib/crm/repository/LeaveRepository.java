package com.sakib.crm.repository;

import com.sakib.crm.entity.Leave;
import com.sakib.crm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRepository extends JpaRepository<Leave, Long> {

    List<Leave> findByUserUsernameOrderByIdDesc(String username);
//@Query("""
//    SELECT l FROM Leave l
//    WHERE
//        (l.user.username = :username)
//    OR
//        (l.handoverEmployeeId.username = :username AND l.status = 'APPROVED')
//    ORDER BY l.id DESC
//""")
//List<Leave> findLeavesForUserOrHandover(String username);
    List<Leave> findAllByOrderByIdDesc();

    List<Leave> findByHandoverEmployeeId_IdOrderByStartDateDesc(Long userId);


    List<Leave> findByUserAndStatusAndStartDateBetween(User user, String status, LocalDate from, LocalDate to);
    long countByUser_UsernameAndStatus(String username, String status);



}
