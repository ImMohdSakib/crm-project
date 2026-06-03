package com.sakib.crm.controller;

import com.sakib.crm.dto.LeaveDto;
import com.sakib.crm.entity.Project;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.ProjectRepository;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.LeaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/leave")
public class LeaveController {

    @Autowired
    private LeaveService leaveService;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProjectRepository projectRepository;


    @GetMapping("/list")
    public String listLeave(Model model, Authentication auth) {
        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        model.addAttribute("isAdmin", isAdmin);
        return "leave/leave-list"; // tumhara HTML page
    }


    @GetMapping("/list-data")
    @ResponseBody
    public List<LeaveDto> getLeaveApi(Authentication auth) {

        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return leaveService.getAllLeaves(); // Admin → sab dekh sakta hai
        } else {
            return leaveService.getLeavesByUser(auth.getName()); // Employee → apni leaves
        }
    }


    // =========================
    // ➤ APPLY PAGE
    // =========================
    @GetMapping("/apply")
    public String showApplyPage(Model model) {

        // 🔥 Employees list bhejo
        List<User> employees = userRepository.findAllByRole(Role.EMPLOYEE);
        model. addAttribute("employees", employees);

        // 🔥 Projects list
        List<Project> projects = projectRepository.findAll();
        model.addAttribute("projects", projects);


        model.addAttribute("leave", new LeaveDto());
        return "leave/leave-apply";
    }

    // =========================
    // ➤ SAVE LEAVE (Employee)
    // =========================
    @PostMapping("/save")
    public String applyLeave(@ModelAttribute("leave") LeaveDto dto,
                             Authentication auth, List<MultipartFile> files) {

        leaveService.applyLeave(dto, auth.getName(), files);

        return "redirect:/leave/list";
    }


    // =========================
    // ➤ VIEW
    // =========================


//    IDOR (Insecure Direct Object Reference) Problem - Matlab koi bhi employee kisi bhi leave application ko dekh sakta hai, chahe wo uska na ho.

//    @GetMapping("/view/{id}")
//    public String viewLeave(@PathVariable Long id, Model model) {
//
//        LeaveDto leave = leaveService.getLeaveById(id);
//        model.addAttribute("leave", leave);
//
//        return "leave/leave-view";
//    }

//    Without IDOR - Matlb ab koi bhi employee sirf apni leave application ko dekh sakta hai, aur admin sabko dekh sakta hai.
    @GetMapping("/view/{id}")
    public String viewLeave(@PathVariable Long id, Model model, Authentication auth) {

        //        Current Logged-in User
        User loggedInUser = userRepository.findByUsernameOrderByIdDesc(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        LeaveDto leave = leaveService.getLeaveById(id);

//        SECURITY CHECK
//        boolean isAdmin = loggedInUser.getRole().name().equals("ROLE_ADMIN");
        boolean isAdmin = loggedInUser.getRole() == Role.ADMIN;
        boolean isOwner = leave.getUserId().equals(loggedInUser.getId());


        // Agar Admin nahi hai AND Owner bhi nahi hai -> Access Denied
        if (!isAdmin && !isOwner) {
            return "redirect:/leave/list?error=unauthorized";
            // Ya ek custom error page return kar sakte ho
        }

        model.addAttribute("leave", leave);

        return "leave/leave-view";
    }

    // =========================
    // ➤ EDIT PAGE
    // =========================
    @GetMapping("/edit/{id}")
    public String editLeave(@PathVariable Long id, Model model, Authentication auth) {


        User loggedInUser = userRepository.findByUsernameOrderByIdDesc(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));


        LeaveDto leave = leaveService.getLeaveById(id);

        if ("APPROVED".equals(leave.getStatus()) || "REJECTED".equals(leave.getStatus())) {
            // Agar employee try kar raha hai to error do
            // Agar Admin ko bhi edit mana hai to ye condition universal hai
            return "redirect:/leave/list?error=locked";
        }

        boolean isAdmin = loggedInUser.getRole() == Role.ADMIN;
        boolean isOwner = leave.getUserId().equals(loggedInUser.getId());

        if (!isAdmin && !isOwner) {
            return "redirect:/leave/list?error=unauthorized";
        }
        model.addAttribute("leave", leave);

        List<User> employees = userRepository.findAllByRole(Role.EMPLOYEE);
        model.addAttribute("employees", employees);

        List<Project> projects = projectRepository.findAll();
        model.addAttribute("projects", projects);


        return "leave/leave-edit";
    }

    // =========================
    // ➤ UPDATE (Admin + Employee)
    // =========================

    @PostMapping("/update")
    public String updateLeave(@ModelAttribute("leave") LeaveDto dto, Authentication auth) {

        //  Current Logged-in User
        User loggedInUser = userRepository.findByUsernameOrderByIdDesc(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        //  Role Check
        boolean isAdmin = loggedInUser.getRole() == Role.ADMIN;

        //  Security Check
        LeaveDto existingLeave = leaveService.getLeaveById(dto.getId());
        boolean isOwner = existingLeave.getUserId().equals(loggedInUser.getId());

        if (!isAdmin && !isOwner) {
            return "redirect:/leave/list?error=unauthorized";
        }

        //  Update Call
        leaveService.updateLeave(dto.getId(), dto, auth.getName(), isAdmin);

        return "redirect:/leave/list";
    }


    // =========================
    // ➤ DELETE
    // =========================
//    @GetMapping("/delete/{id}")
//    public String deleteLeave(@PathVariable Long id) {
//
//        leaveService.deleteLeave(id);
//
//        return "redirect:/leave/list";
//    }


    @PostMapping("/reject/{id}")
    @ResponseBody
    public Map<String, String> rejectLeave(@PathVariable Long id,
                                           @RequestBody LeaveDto dto,
                                           Authentication auth) {

        leaveService.rejectLeave(id, dto, auth.getName());

        return Map.of("status", "success");
    }


    @PostMapping("/approve/{id}")
    @ResponseBody
    public Map<String, String> approveLeave(@PathVariable Long id,
                                            Authentication auth) {

        leaveService.approveLeave(id, auth.getName());

        return Map.of("status", "approved");
    }





}