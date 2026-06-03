package com.sakib.crm.controller;

import com.sakib.crm.dto.AssignmentDto;
import com.sakib.crm.dto.UserDto;
import com.sakib.crm.entity.Assignment;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.AssignmentRepository;
import com.sakib.crm.repository.ComplaintRepository;
import com.sakib.crm.repository.LeaveRepository;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Controller
public class EmployeeController {

    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AssignmentRepository assignmentRepository;
    @Autowired
    private AssignmentService assignmentService;
    @Autowired
    private ComplaintRepository complaintRepository;
    @Autowired
    private ComplaintService complaintService;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private LeaveRepository leaveRepository;
    @Autowired
    private LeaveService leaveService;


    @GetMapping("/employee/dashboard")
    public String employeeDashboard(Model model, Authentication auth) {
        String username = auth.getName();
        User user = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ Corrected repository method
        List<Assignment> allAssignments = assignmentRepository.findByAssignedEmployeeIdOrderByCreatedAtDesc(user);

        long total     = allAssignments.size();
        long pending   = allAssignments.stream()
                .filter(a -> "PENDING".equals(a.getStatus())).count();
        long inProg    = allAssignments.stream()
                .filter(a -> "IN_PROGRESS".equals(a.getStatus())).count();
        long completed = allAssignments.stream()
                .filter(a -> "COMPLETED".equals(a.getStatus())).count();

        // ✅ Average progress
        double avg = allAssignments.stream()
                .mapToInt(a -> a.getProgress() != null ? a.getProgress() : 0)
                .average().orElse(0);

        // ✅ Nearest upcoming deadline
        Assignment nearest = allAssignments.stream()
                .filter(a -> a.getDeadline() != null
                        && a.getDeadline().after(new Date())
                        && !"COMPLETED".equalsIgnoreCase(a.getStatus()))
                .min(Comparator.comparing(Assignment::getDeadline))
                .orElse(null);

//      DTO me convert
        AssignmentDto nearestDto = nearest != null ? assignmentService.mapToDto(nearest) : null;

        //  Top 5 assignments as DTO
        List<AssignmentDto> top5 = allAssignments.stream()
                .limit(5)
                .map(assignmentService::mapToDto) // ← yeh add karna hoga (neeche bataya)
                .toList();

        model.addAttribute("myTotalAssignments", total);
        model.addAttribute("myPending",          pending);
        model.addAttribute("myInProgress",       inProg);
        model.addAttribute("myCompleted",        completed);
        model.addAttribute("avgProgress",        (int) avg);
        model.addAttribute("myAssignments",      top5);
        model.addAttribute("nearestDeadline",    nearestDto);

        //  Complaint counts
        model.addAttribute("myComplaints",
                complaintRepository.countByEmployee_Username(username));
        model.addAttribute("myComplaintsList",
                complaintRepository.findTop5ByEmployee_UsernameOrderByCreatedAtDesc(username)
                        .stream().map(complaintService::mapToDto).toList());

        //  Notifications
        model.addAttribute("myNotifications",
                notificationService.getMyNotifications(username)
                        .stream().limit(5).toList());

        model.addAttribute("admin", user);

        // Leave summary
        model.addAttribute("myLeaves",
                leaveRepository.findByUserUsernameOrderByIdDesc(username)
                        .stream().limit(2).map(leaveService::mapToDto).toList()
        );
        model.addAttribute("myPendingLeaves",
                leaveRepository.countByUser_UsernameAndStatus(username, "PENDING")
        );
        model.addAttribute("myApprovedLeaves",
                leaveRepository.countByUser_UsernameAndStatus(username, "APPROVED")
        );

        return "employee/employee-dashboard";
    }


    @GetMapping("/employees/list")
    public String employeeList(Model model, Authentication auth) {
//        User admin = userRepository.findByUsernameOrderByIdDesc(auth.getName()).orElseThrow();
//        model.addAttribute("admin", admin);
        return "employee/employee-list";
    }

    @GetMapping("/employees/employees-data")
    @ResponseBody
    public List<UserDto> adminListData(Authentication auth) {
        User loggedInUser = userService.findByUsername(auth.getName());

        if (loggedInUser.getRole() == Role.ADMIN) {
            return userService.getAllByRole(Role.EMPLOYEE);
        }
        UserDto employeeDto = userService.getByUsername(auth.getName());
        return List.of(employeeDto);

    }

    @GetMapping("/employee/view-user/{id}")
    public String viewUser(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);
        model.addAttribute("viewUser", user);
        return "employee/employee-view-user";
    }

    // Registration
    @GetMapping("/employee/add-employee")
    public String register(Model model) {
        model.addAttribute("userDto", new UserDto());
        return "employee/employee-add";
    }

    @PostMapping("/register/employee")
    public String saveEmployee(@ModelAttribute("userDto") UserDto dto,
                               @RequestParam(value = "image", required = false) MultipartFile image,
                               Authentication authentication) {

        userService.saveEmployee(dto, authentication.getName(), image);
        return "redirect:/employees/list";
    }




    @GetMapping("/employee/edit/{id}")
    public String editEmployee(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);

        model.addAttribute("user", user);
        return "employee/employee-edit";
    }

    // Update Admin
    @PostMapping("/employee/update")
    public String updateEmployee(
            @ModelAttribute User formUser,
            @RequestParam("image") MultipartFile image, RedirectAttributes redirectAttributes) throws IOException {

        userService.updateUser(formUser, image);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Employee updated successfully!"
        );
        return "redirect:/employees/list?success=updated";
    }


//    @GetMapping("/employee/delete/{id}")
//    public String deleteEmployee(@PathVariable Long id) {
//        userService.deleteById(id);
//        return "redirect:/employees/list?success=deleted";
//    }

    @GetMapping("/employee/delete/{id}")
    public String deleteEmployee(@PathVariable Long id) {
        try {
            userService.deleteById(id);
            return "redirect:/employees/list?success=deleted";
        } catch (Exception e) {
            return "redirect:/employees/list?error=converted";
        }
    }





}