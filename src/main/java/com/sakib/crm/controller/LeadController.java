package com.sakib.crm.controller;

import com.sakib.crm.dto.AssignmentDto;
import com.sakib.crm.dto.LeadDto;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.LeadService;
import com.sakib.crm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/leads")
public class LeadController {

    @Autowired
    private UserService userService;
    @Autowired
    private LeadService leadService;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/add")
    public String addLeadForm(Model model) {
        {
            model.addAttribute("leadDto", new LeadDto());
            model.addAttribute("employees", userService.getAllEmployees());
            return "leads/add-lead";
        }
    }

    @PostMapping("/save")
    public String saveLead(@ModelAttribute LeadDto ledDto, Authentication auth) {
        {
            leadService.saveLead(ledDto, auth.getName());
//            return "redirect:/leads/list";
            return "redirect:/leads/list?success=saved";
        }
    }

    @GetMapping("/list")
    public String listLead() {
        {
            return "leads/lead-list";
        }
    }


    @GetMapping("/api")
    @ResponseBody
    public List<LeadDto> getLeadsApi(Authentication auth) {

        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return leadService.getAllLeads();
        } else {
            return leadService.getLeadsByEmployee(auth.getName());
        }
    }

    @PostMapping("/update-status")
    @ResponseBody
    public ResponseEntity<?> updateStatus(@RequestParam Long id,
                                          @RequestParam String status, Authentication auth) {
        try {
            leadService.updateLeadStatus(id, status, auth.getName());
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating status");
        }
    }

    @PostMapping("/update-followup-date")
    public ResponseEntity<?> updateFollowupDate(
            @RequestParam Long id,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") Date nextFollowupDate,
            Authentication authentication) {

        leadService.updateFollowupDate(
                id,
                nextFollowupDate,
                authentication.getName()
        );

        return ResponseEntity.ok().build();
    }


    // EDIT FORM
    @GetMapping("/edit/{id}")
    public String editLead(@PathVariable Long id, Model model, Authentication auth) {

        //        Current Logged-in User
        User loggedInUser = userRepository.findByUsernameOrderByIdDesc(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        LeadDto lead = leadService.getLeadById(id);
//        SECURITY CHECK
        boolean isAnAdmin = loggedInUser.getRole() == Role.ADMIN;
        boolean isOwner = lead.getEmployeeId().equals(loggedInUser.getId());

        // Agar Admin nahi hai AND Owner bhi nahi hai -> Access Denied
        if (!isAnAdmin && !isOwner) {
            return "redirect:/leads/list?error=unauthorized";
            // Ya ek custom error page return kar sakte ho
        }


        LeadDto leadDto = leadService.getLeadById(id);

        if ("CONVERTED".equals(leadDto.getFollowupStatus())) {
            return "redirect:/leads/list?error=converted-edit";
        }


        model.addAttribute("leadDto", leadDto);
        model.addAttribute("employees", userService.getAllEmployees());
        return "leads/lead-edit";
    }


    // UPDATE
    @PostMapping("/update")
    public String updateLead(@ModelAttribute LeadDto dto) {

        leadService.updateLead(dto);
        return "redirect:/leads/list?success=updated";
    }

    @GetMapping("/delete/{id}")
    public String deleteLead(@PathVariable Long id) {
        try {
            leadService.deleteLead(id);
            return "redirect:/leads/list?deleted=true";
        } catch (Exception e) {
            return "redirect:/leads/list?error=converted";
        }
    }


    @GetMapping("/view/{id}")
    public String viewLead(@PathVariable Long id, Model model, Authentication auth) {

        //        Current Logged-in User
        User loggedInUser = userRepository.findByUsernameOrderByIdDesc(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        LeadDto lead = leadService.getLeadById(id);
//        SECURITY CHECK
        boolean isAnAdmin = loggedInUser.getRole() == Role.ADMIN;
        boolean isOwner = lead.getEmployeeId().equals(loggedInUser.getId());

        // Agar Admin nahi hai AND Owner bhi nahi hai -> Access Denied
        if (!isAnAdmin && !isOwner) {
            return "redirect:/leads/list?error=unauthorized";
        }


        LeadDto leadDto = leadService.getLeadById(id);

        if (leadDto == null) {
            model.addAttribute("message", "Lead with ID " + id + " not found");
            return "error/404";   // ya jo bhi error page hai
        }

        model.addAttribute("leadDto", leadDto);
        return "leads/lead-view";
    }



    @GetMapping("/add-note/{id}")
    public String showAddNotePage(@PathVariable("id") Long id, Model model) {
        model.addAttribute("leadId", id);
        return "lead-add-note";
    }


    // 2️⃣ Save Note
    @PostMapping("/save-note")
    public String saveNote(@RequestParam("leadId") Long leadId,
                           @RequestParam("note") String note) {

        leadService.addNoteToLead(leadId, note);

        return "redirect:/leads/list";
    }






}
