package com.sakib.crm.controller;

import com.sakib.crm.dto.PayrollDto;
import com.sakib.crm.entity.Payroll;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.PayrollRepository;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.PayrollService;
import com.sakib.crm.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/payroll")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService payrollService;
    private final PayrollRepository payrollRepository;
    private final UserService userService;
    @Autowired
    private UserRepository userRepository;

    // ── Admin: List page ──
    @GetMapping("/all")
    public String allPayrolls(Model model, Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        //        Current Logged-in User
        User loggedInUser = userRepository.findByUsernameOrderByIdDesc(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        boolean isAnAdmin = loggedInUser.getRole() == Role.ADMIN;

        // Agar Admin nahi hai AND Owner bhi nahi hai -> Access Denied
        if (!isAnAdmin ) {
            return "redirect:/employee/dashboard?error=unauthorized";
            // Ya ek custom error page return kar sakte ho
        }
        model.addAttribute("admin", user);
        model.addAttribute("paidCount",    payrollRepository.countByPaymentStatus("PAID"));
        model.addAttribute("pendingCount", payrollRepository.countByPaymentStatus("PENDING"));
        return "payroll/payroll-list";
    }

    // ── Employee: My payslips page ──
    @GetMapping("/my-payslips")
    public String myPayslips(Model model, Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        model.addAttribute("admin", user);
        return "payroll/my-payslips";
    }




    // ── JSON: DataTable data ──
    @GetMapping("/list-data")
    @ResponseBody
    public List<PayrollDto> listData(Authentication auth) {

        User user = userService.findByUsername(auth.getName());
        if (user.getRole() == Role.ADMIN) {
            return payrollService.getAllPayrolls();
        }
        return payrollService.getMyPayrolls(auth.getName());
    }





    // ── Generate form ──
    @GetMapping("/generate")
    public String generateForm(Model model, Authentication auth) {
        User user = userService.findByUsername(auth.getName());

        User loggedInUser = userRepository.findByUsernameOrderByIdDesc(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        boolean isAnAdmin = loggedInUser.getRole() == Role.ADMIN;

        // Agar Admin nahi hai AND Owner bhi nahi hai -> Access Denied
        if (!isAnAdmin ) {
            return "redirect:/employee/dashboard?error=unauthorized";
            // Ya ek custom error page return kar sakte ho
        }
        model.addAttribute("admin", user);
        model.addAttribute("employees", userService.getAllByRole(Role.EMPLOYEE));
        model.addAttribute("payrollDto", new PayrollDto());
        return "payroll/generate-payroll";
    }

    // ── Generate save — bilkul simple, same pattern as assignment ──
    @PostMapping("/generate")
    public String generatePayroll(
            @ModelAttribute("payrollDto") PayrollDto dto,
            Model model,
            Authentication auth) {

        User loggedInUser = userRepository.findByUsernameOrderByIdDesc(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        boolean isAnAdmin = loggedInUser.getRole() == Role.ADMIN;

        // Agar Admin nahi hai AND Owner bhi nahi hai -> Access Denied
        if (!isAnAdmin ) {
            return "redirect:/employee/dashboard?error=unauthorized";
            // Ya ek custom error page return kar sakte ho
        }

        try {
            PayrollDto saved = payrollService.generatePayroll(dto);
            return "redirect:/payroll/view/" + saved.getId() + "?success=generated";

        } catch (Exception e) {
            // Error hone par form wapas dikhao
            User user = userService.findByUsername(auth.getName());
            model.addAttribute("admin", user);
            model.addAttribute("employees", userService.getAllByRole(Role.EMPLOYEE));
            model.addAttribute("error", e.getMessage());
            return "payroll/generate-payroll";
        }
    }











    // ── Admin: Generate form ──
//    @GetMapping("/generate")
//    public String generateForm(Model model, Authentication auth) {
//        User user = userService.findByUsername(auth.getName());
//        model.addAttribute("admin", user);
//        model.addAttribute("employees", userService.getAllByRole(Role.EMPLOYEE));
//        return "payroll/generate-payroll";
//    }

    // ── Admin: Generate — JSON response ──
    // ✅ FIX: @RequestBody se @RequestParam mein change kiya
    //    Kyunki CSRF ke saath JSON bhejne mein problem hoti hai
//    @PostMapping("/generate")
//    @ResponseBody
//    public Map<String, Object> generatePayroll(
//            @RequestParam Long employeeId,
//            @RequestParam String month,
//            @RequestParam int year,
//            @RequestParam(defaultValue = "26") int totalWorkingDays,
//            @RequestParam(required = false, defaultValue = "") String department,
//            @RequestParam(required = false, defaultValue = "0") double basicSalary,
//            @RequestParam(required = false, defaultValue = "0") double hra,
//            @RequestParam(required = false, defaultValue = "0") double da,
//            @RequestParam(required = false, defaultValue = "0") double ta,
//            @RequestParam(required = false, defaultValue = "0") double bonus,
//            @RequestParam(required = false, defaultValue = "0") double incentives,
//            @RequestParam(required = false, defaultValue = "0") double tax,
//            @RequestParam(required = false, defaultValue = "0") double otherDeductions,
//            @RequestParam(required = false, defaultValue = "") String remarks
//    ) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            PayrollDto dto = PayrollDto.builder()
//                    .employeeId(employeeId)
//                    .month(month)
//                    .year(year)
//                    .totalWorkingDays(totalWorkingDays)
//                    .department(department)
//                    .basicSalary(basicSalary)
//                    .hra(hra)
//                    .da(da)
//                    .ta(ta)
//                    .bonus(bonus)
//                    .incentives(incentives)
//                    .tax(tax)
//                    .otherDeductions(otherDeductions)
//                    .remarks(remarks)
//                    .build();
//
//            PayrollDto saved = payrollService.generatePayroll(dto);
//            response.put("success", true);
//            response.put("id", saved.getId());
//            response.put("netSalary", saved.getNetSalary());
//            response.put("message", "Payroll generated successfully!");
//        } catch (Exception e) {
//            response.put("success", false);
//            response.put("error", e.getMessage());
//        }
//        return response;
//    }

    // ── View payslip ──
    @GetMapping("/view/{id}")
    public String viewPayroll(@PathVariable Long id, Model model, Authentication auth) {
        User user = userService.findByUsername(auth.getName());
        PayrollDto payroll = payrollService.getById(id);

        // Security check
        if (user.getRole() != Role.ADMIN && !payroll.getEmployeeId().equals(user.getId())) {
            return "redirect:/payroll/my-payslips";
        }

        model.addAttribute("admin", user);
        model.addAttribute("payroll", payroll);
        model.addAttribute("isAdmin", user.getRole() == Role.ADMIN);
        return "payroll/payroll-view";
    }

    // ── Admin: Mark as paid ──
    @PostMapping("/update-payment")
    @ResponseBody
    public Map<String, String> updatePayment(
            @RequestParam Long id,
            @RequestParam String status,
            @RequestParam(required = false, defaultValue = "") String mode,
            @RequestParam(required = false, defaultValue = "") String transactionId) {
        payrollService.updatePaymentStatus(id, status, mode, transactionId);
        return Map.of("status", "ok");
    }

    // ── Admin: Update salary amounts ──
    @PostMapping("/update/{id}")
    @ResponseBody
    public Map<String, Object> updatePayroll(
            @PathVariable Long id,
            @RequestParam double basicSalary,
            @RequestParam(defaultValue = "0") double hra,
            @RequestParam(defaultValue = "0") double da,
            @RequestParam(defaultValue = "0") double ta,
            @RequestParam(defaultValue = "0") double bonus,
            @RequestParam(defaultValue = "0") double incentives,
            @RequestParam(defaultValue = "0") double tax,
            @RequestParam(defaultValue = "0") double otherDeductions,
            @RequestParam(required = false, defaultValue = "") String remarks,
            @RequestParam(required = false, defaultValue = "") String paymentMode
    ) {
        Map<String, Object> response = new HashMap<>();
        try {
            PayrollDto dto = PayrollDto.builder()
                    .basicSalary(basicSalary)
                    .hra(hra).da(da).ta(ta)
                    .bonus(bonus).incentives(incentives)
                    .tax(tax).otherDeductions(otherDeductions)
                    .remarks(remarks).paymentMode(paymentMode)
                    .build();

            PayrollDto updated = payrollService.updatePayroll(id, dto);
            response.put("success", true);
            response.put("netSalary", updated.getNetSalary());
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }
        return response;
    }
}
