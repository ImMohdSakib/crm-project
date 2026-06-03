package com.sakib.crm.service;

import com.sakib.crm.dto.PayrollDto;
import com.sakib.crm.entity.Payroll;

import java.util.List;

public interface PayrollService {

    // Admin: Generate payroll for one employee for a month
    PayrollDto generatePayroll(PayrollDto dto);

    // Admin: Get all payrolls
    List<PayrollDto> getAllPayrolls();

    // Employee: Get own payrolls
    List<PayrollDto> getMyPayrolls(String username);

    // View single
    PayrollDto getById(Long id);

    // Admin: Update payment status
    void updatePaymentStatus(Long id, String status, String mode, String transactionId);

    // Admin: Update payroll (salary corrections)
    PayrollDto updatePayroll(Long id, PayrollDto dto);
    PayrollDto mapToDto(Payroll p);
}
