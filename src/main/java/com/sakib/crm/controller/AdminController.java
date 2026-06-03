package com.sakib.crm.controller;

import com.sakib.crm.dto.UserDto;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.*;
import com.sakib.crm.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class AdminController {

    @Autowired
    private UserService userService;
    @Autowired
    private ClientService clientService;
    @Autowired
    private LeadService leadService;
    @Autowired
    private LeadRepository leadRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AssignmentRepository assignmentRepository;
    @Autowired
    private ComplaintRepository complaintRepository;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private AssignmentService assignmentService;
    @Autowired
    private PayrollRepository payrollRepository;
    @Autowired
    private PayrollService payrollService;

//  Admin Dashboard
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {

        model.addAttribute("totalLeads",       leadRepository.count());
        model.addAttribute("totalClients",     clientRepository.count());
        model.addAttribute("totalProjects",    projectRepository.count());
        model.addAttribute("totalAssignments", assignmentRepository.count());
        model.addAttribute("totalEmployees",   userRepository.countByRole(Role.EMPLOYEE));
        model.addAttribute("pendingComplaints",complaintRepository.countByStatus("PENDING"));

        // Lead by status
        model.addAttribute("leadsNew",       leadRepository.countByFollowupStatus("NEW"));
        model.addAttribute("leadsContacted", leadRepository.countByFollowupStatus("CONTACTED"));
        model.addAttribute("leadsFollowUp",  leadRepository.countByFollowupStatus("FOLLOW_UP"));
        model.addAttribute("leadsConverted", leadRepository.countByFollowupStatus("CONVERTED"));
        model.addAttribute("leadsRejected",  leadRepository.countByFollowupStatus("REJECTED"));

        // Assignment by status
        model.addAttribute("assignPending",    assignmentRepository.countByStatus("PENDING"));
        model.addAttribute("assignInProgress", assignmentRepository.countByStatus("IN_PROGRESS"));
        model.addAttribute("assignCompleted",  assignmentRepository.countByStatus("COMPLETED"));
        model.addAttribute("assignCancelled",  assignmentRepository.countByStatus("CANCELLED"));

        // Recent data (limit 5)
        model.addAttribute("recentLeads",       leadRepository.findTop5ByOrderByCreatedAtDesc());
        model.addAttribute("recentComplaints",  complaintRepository.findTop5ByOrderByCreatedAtDesc());

        model.addAttribute("recentAssignments",
                assignmentRepository.findTop5ByOrderByCreatedAtDesc()
                        .stream()
                        .map(assignmentService::mapToDto)
                        .collect(java.util.stream.Collectors.toList())
        );
        model.addAttribute("recentActivities",  notificationService.getRecentActivity());


        model.addAttribute("payrollPaid",    payrollRepository.countByPaymentStatus("PAID"));
        model.addAttribute("payrollPending", payrollRepository.countByPaymentStatus("PENDING"));
        model.addAttribute("recentPayrolls",
                payrollRepository.findTop5ByOrderByCreatedAtDesc()
                        .stream().map(payrollService::mapToDto).toList()
        );

//        model.addAttribute("admin");
        return "admin/admin-dashboard";
    }


    // Admin List
    @GetMapping("/admin/list")
    public String adminList(Model model, Authentication auth) {
//        User admin = userRepository.findByUsernameOrderByIdDesc(auth.getName()).orElseThrow();
//        model.addAttribute("admin", admin);
        return "admin/admin-list";
    }
//  Admin List Data (for DataTables)
    @GetMapping("/admin/list-data")
    @ResponseBody
    public List<UserDto> adminListData() {
        return userService.getAllByRole(Role.ADMIN);
    }


    // Registration Page
    @GetMapping("/admin/add")
    public String register(Model model) {
        model.addAttribute("userDto", new UserDto());
        return "admin/add-admin";
    }
//  Save Admin
    @PostMapping("/admin/register")
    public String registerUser(@ModelAttribute("userDto") UserDto userDto,
                               @RequestParam("image") MultipartFile image) throws IOException {
        userService.registerUser(userDto, image);
        return "redirect:/admin/list";
    }
//    Admin Details
    @GetMapping("/admin/view-user/{id}")
    public String viewUser(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);
        model.addAttribute("viewUser", user);
        return "admin/view-user";
    }

//    Admin Edit Page
    @GetMapping("/admin/edit/{id}")
    public String editAdmin(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);

        model.addAttribute("user", user);
        return "admin/admin-edit";
    }

    // Update Admin
    @PostMapping("/admin/update")
    public String updateUser(
            @ModelAttribute User formUser,
            @RequestParam("image") MultipartFile image, RedirectAttributes redirectAttributes) throws IOException {

        userService.updateUser(formUser, image);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Admin updated successfully!"
        );
        return "redirect:/admin/list?success=updated";
    }

//   Delete Admin
    @GetMapping("/admin/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteById(id);
        return "redirect:/admin/list?success=deleted";
    }


//  Admin isko nhi krr sakta hai kyonki SecurityConfig me hamne /admin/** ko admin role ke liye restrict kiya hai, toh ye endpoint sirf admin ke liye hi accessible hoga. Isliye isme koi extra check ki zarurat nahi hai.
    @PostMapping("/admin/toggle-status/{id}")
    @ResponseBody
    public Map<String, String> toggleStatus(
            @PathVariable Long id,
            @RequestParam boolean isActive) {
        userService.updateActiveStatus(id, isActive);
        return Map.of("status", "ok");
    }




    // Username/Email checks (kept here, but could move to a UtilityController)
    @GetMapping("/check-username")
    @ResponseBody
    public String checkUsername(@RequestParam String username) {
        return userService.isUsernameAvailable(username) ? "AVAILABLE" : "NOT_AVAILABLE";
    }

    @GetMapping("/check-email")
    @ResponseBody
    public String checkEmail(@RequestParam String email) {
        return userService.isEmailAvailable(email) ? "AVAILABLE" : "NOT_AVAILABLE";
    }



}