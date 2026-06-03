package com.sakib.crm.repository;

import com.sakib.crm.entity.Payroll;
import com.sakib.crm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    List<Payroll> findAllByOrderByYearDescMonthDesc();

    List<Payroll> findByEmployeeOrderByYearDescMonthDesc(User employee);

    // Check if payroll already generated for employee+month+year
    Optional<Payroll> findByEmployeeAndMonthAndYear(User employee, String month, int year);

    List<Payroll> findByMonthAndYear(String month, int year);

    long countByPaymentStatus(String status);
    List<Payroll> findByEmployeeId(Long employeeId);

    List<Payroll> findTop5ByOrderByCreatedAtDesc();

}
