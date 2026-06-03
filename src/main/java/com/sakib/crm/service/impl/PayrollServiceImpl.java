package com.sakib.crm.service.impl;

import com.sakib.crm.dto.PayrollDto;
import com.sakib.crm.entity.*;
import com.sakib.crm.repository.*;
import com.sakib.crm.service.NotificationService;
import com.sakib.crm.service.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PayrollServiceImpl implements PayrollService {

    private final PayrollRepository payrollRepository;
    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRepository leaveRepository;
    private final NotificationService notificationService;

    // ── mapToDto ──
    public PayrollDto mapToDto(Payroll p) {
        return PayrollDto.builder()
                .id(p.getId())
                .employeeId(p.getEmployee() != null ? p.getEmployee().getId() : null)
                .employeeName(p.getEmployee() != null ? p.getEmployee().getName() : "Unknown")
                .department(p.getDepartment())
                .designation(p.getDesignation())
                .month(p.getMonth())
                .year(p.getYear())
                .totalWorkingDays(p.getTotalWorkingDays())
                .presentDays(p.getPresentDays())
                .absentDays(p.getAbsentDays())
                .paidLeaveDays(p.getPaidLeaveDays())
                .unpaidLeaveDays(p.getUnpaidLeaveDays())
                .halfDays(p.getHalfDays())
                .lateDays(p.getLateDays())
                .overtimeHours(p.getOvertimeHours())
                .totalWorkingHours(p.getTotalWorkingHours())
                .basicSalary(p.getBasicSalary())
                .hra(p.getHra())
                .da(p.getDa())
                .ta(p.getTa())
                .bonus(p.getBonus())
                .incentives(p.getIncentives())
                .grossSalary(p.getGrossSalary())
                .pf(p.getPf())
                .esi(p.getEsi())
                .tax(p.getTax())
                .leaveDeduction(p.getLeaveDeduction())
                .lateDeduction(p.getLateDeduction())
                .otherDeductions(p.getOtherDeductions())
                .netSalary(p.getNetSalary())
                .paymentStatus(p.getPaymentStatus())
                .paymentMode(p.getPaymentMode())
                .transactionId(p.getTransactionId())
                .remarks(p.getRemarks())
                .salaryDate(p.getSalaryDate())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }



    // =========================
    // ➤ ----------------------------------------Starts Generate PayRoll-----------------------------------------------
    // =========================
    @Override
    public PayrollDto generatePayroll(PayrollDto dto) {

        // ========================
        // 1. Employee & Duplicate Check
        // ========================
        User employee = userRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        String month = dto.getMonth().toUpperCase();

        // Agar payroll pehle se hai toh error
        payrollRepository.findByEmployeeAndMonthAndYear(employee, month, dto.getYear())
                .ifPresent(p -> { throw new RuntimeException("Payroll already generated!"); });

        // ========================
        // 2. Dates Setup
        // ========================
        int monthNum = Month.valueOf(month).getValue();
        LocalDate start = LocalDate.of(dto.getYear(), monthNum, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        // ========================
        // 3. Attendance Calculation
        // ========================
        List<Attendance> attendances = attendanceRepository.findByUserAndAttendanceDateBetween(employee, start, end);

//      Variables initialize kiye
        int presentDays = 0, lateDays = 0, halfDays = 0, totalWorkHrs = 0;

//      Ek hi loop mein sab count kar liya
        for (Attendance a : attendances) {
            String status = a.getStatus();

            if ("PRESENT".equals(status)) presentDays++;
            else if ("LATE".equals(status)) lateDays++;
            else if ("HALF_DAY".equals(status)) halfDays++;

            // Minutes ko hours mein convert kiya
            if (a.getTotalWorkingMinutes() != null) {
                totalWorkHrs += (int) (a.getTotalWorkingMinutes() / 60);
            }
        }

        int totalPresent = presentDays + lateDays;


        // ========================
        // 4. Leave Calculation
        // ========================
        List<Leave> leaves = leaveRepository.findByUserAndStatusAndStartDateBetween(employee, "APPROVED", start, end);

        int paidLeaveDays = leaves.stream()
                .filter(l -> !"UNPAID".equalsIgnoreCase(l.getLeaveType()))
                .mapToInt(l -> l.getTotalDays() != null ? l.getTotalDays().intValue() : 0)
                .sum();

        int unpaidLeaveDays = leaves.stream()
                .filter(l -> "UNPAID".equalsIgnoreCase(l.getLeaveType()))
                .mapToInt(l -> l.getTotalDays() != null ? l.getTotalDays().intValue() : 0)
                .sum();

        // ========================
        // 5. Days & Absent Calculation
        // ========================
        int totalWorkingDays = dto.getTotalWorkingDays() > 0 ? dto.getTotalWorkingDays() : start.lengthOfMonth();

        // Simple Formula: Absent = Total - (Present + Paid Leave + Unpaid Leave + Half Day)
        int absentDays = totalWorkingDays - totalPresent - paidLeaveDays - unpaidLeaveDays - halfDays;
        if (absentDays < 0) absentDays = 0; // Negative nahi hona chahiye

        // ========================
        // 6. Salary Calculation (Bilkul JS ki tarah simple)
        // ========================
        double basic = dto.getBasicSalary();

        // Gross Salary
        double gross = basic + dto.getHra() + dto.getDa() + dto.getTa() + dto.getBonus() + dto.getIncentives();

        // PF (12% of Basic)
        double pf = basic * 0.12;

        // ESI (Agar Gross <= 21000 hai toh 0.75%)
        double esi = gross <= 21000 ? gross * 0.0075 : 0;

        // Per Day Salary (Deductions ke liye)
        double perDay = basic / totalWorkingDays;

        // Deductions
        double leaveDed = perDay * unpaidLeaveDays;
        double lateDed  = perDay * 0.1 * lateDays;   // 10% deduction for late
        double halfDed  = perDay * 0.5 * halfDays;   // 50% deduction for half day

        // Total Deductions
        double totalDed = pf + esi + dto.getTax() + leaveDed + lateDed + halfDed + dto.getOtherDeductions();

        // Net Salary
        double net = Math.max(0, gross - totalDed);

        // ========================
        // 7. Build & Save Payroll
        // ========================
        Payroll payroll = Payroll.builder()
                .employee(employee)
                .month(month)
                .year(dto.getYear())
                .totalWorkingDays(totalWorkingDays)
                .presentDays(totalPresent)
                .absentDays(absentDays)
                .paidLeaveDays(paidLeaveDays)
                .unpaidLeaveDays(unpaidLeaveDays)
                .halfDays(halfDays)
                .lateDays(lateDays)
                .totalWorkingHours(totalWorkHrs)
                .basicSalary(basic)
                .hra(dto.getHra())
                .da(dto.getDa())
                .ta(dto.getTa())
                .bonus(dto.getBonus())
                .incentives(dto.getIncentives())
                .grossSalary(gross)
                .pf(pf)
                .esi(esi)
                .tax(dto.getTax())
                .leaveDeduction(leaveDed)
                .lateDeduction(lateDed)
                .otherDeductions(dto.getOtherDeductions() + halfDed)
                .netSalary(net)
                .paymentStatus("PENDING")
                .salaryDate(end)
                .remarks(dto.getRemarks())
                .build();

        Payroll saved = payrollRepository.save(payroll);

        // ========================
        // 8. Notification
        // ========================
        notificationService.send(
                employee.getUsername(),
                "Payslip Ready 📄",
                month + " " + dto.getYear() + " ka payslip generate ho gaya. Net: ₹" + net,
                "GENERAL",
                "/payroll/view/" + saved.getId()
        );

        return mapToDto(saved);
    }

//    ----------------------------------------Ends Generate Payroll-----------------------------------------------------


    // ── Remaining methods ──



    @Override
    public List<PayrollDto> getAllPayrolls() {
        return payrollRepository.findAllByOrderByYearDescMonthDesc()
                .stream().map(this::mapToDto).toList();
    }

    @Override
    public List<PayrollDto> getMyPayrolls(String username) {
        User employee = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return payrollRepository.findByEmployeeOrderByYearDescMonthDesc(employee)
                .stream().map(this::mapToDto).toList();
    }

    @Override
    public PayrollDto getById(Long id) {
        return payrollRepository.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Payroll not found"));
    }

    @Override
    public void updatePaymentStatus(Long id, String status, String mode, String transactionId) {
        Payroll p = payrollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payroll not found"));
        p.setPaymentStatus(status);
        p.setPaymentMode(mode);
        p.setTransactionId(transactionId);
        if ("PAID".equals(status)) p.setSalaryDate(LocalDate.now());
        payrollRepository.save(p);

        if ("PAID".equals(status) && p.getEmployee() != null) {
            notificationService.send(
                    p.getEmployee().getUsername(),
                    "Salary Credited! 💰",
                    p.getMonth() + " " + p.getYear() + " ki salary ₹" + p.getNetSalary() + " credit ho gayi via " + mode,
                    "GENERAL",
                    "/payroll/view/" + id
            );
        }
    }

    @Override
    public PayrollDto updatePayroll(Long id, PayrollDto dto) {
        Payroll p = payrollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payroll not found"));

        p.setBasicSalary(dto.getBasicSalary());
        p.setHra(dto.getHra());
        p.setDa(dto.getDa());
        p.setTa(dto.getTa());
        p.setBonus(dto.getBonus());
        p.setIncentives(dto.getIncentives());
        p.setTax(dto.getTax());
        p.setOtherDeductions(dto.getOtherDeductions());
        p.setRemarks(dto.getRemarks());
        p.setPaymentMode(dto.getPaymentMode());

        // Recalculate
        double gross = p.getBasicSalary() + p.getHra() + p.getDa() + p.getTa() + p.getBonus() + p.getIncentives();
        p.setGrossSalary(r2(gross));
        p.setPf(r2(p.getBasicSalary() * 0.12));
        p.setEsi(gross <= 21000 ? r2(gross * 0.0075) : 0);

        double perDay = p.getTotalWorkingDays() > 0 ? p.getBasicSalary() / p.getTotalWorkingDays() : 0;
        p.setLeaveDeduction(r2(perDay * p.getUnpaidLeaveDays()));
        p.setLateDeduction(r2(perDay * 0.1 * p.getLateDays()));

        double totalDed = p.getPf() + p.getEsi() + p.getTax() + p.getLeaveDeduction() + p.getLateDeduction() + p.getOtherDeductions();
        p.setNetSalary(r2(Math.max(0, gross - totalDed)));

        return mapToDto(payrollRepository.save(p));
    }

    // ── Helper: round to 2 decimals ──
    private double r2(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
