package com.sakib.crm.controller;

import com.sakib.crm.dto.*;
import com.sakib.crm.entity.Assignment;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.AssignmentRepository;
import com.sakib.crm.repository.ProjectRepository;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.AssignmentService;
import com.sakib.crm.service.NotificationService;
import com.sakib.crm.service.ProjectService;
import com.sakib.crm.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/assignment")
public class AssignmentController {

    @Autowired
    private AssignmentService assignmentService;
    @Autowired
    private UserService userService;
    @Autowired
    private AssignmentRepository assignmentRepository;
    @Autowired
    private ProjectService projectService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private NotificationService notificationService;


    @GetMapping("/list")
    public String listLead() {
        {
            return "assignment/assignment-list";
        }
    }


    @GetMapping("/list-data")
    @ResponseBody
    public List<AssignmentDto> getAssignmentApi(Authentication auth) {

        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return assignmentService.getAllAssignment();
        } else {
            return assignmentService.getAssignmentByEmployee(auth.getName());
        }
    }


    @GetMapping("/add")
    public String addAssignmentForm(Model model, Authentication auth) {
        model.addAttribute("assignmentDto", new AssignmentDto());
        model.addAttribute("employees", userService.getAllEmployees());
        model.addAttribute("projects", projectService.getAllProject());
        return "assignment/add-assignment";
    }

    @PostMapping("/save")
    public String saveAssignment(
            @Valid @ModelAttribute("assignmentDto") AssignmentDto dto,
            BindingResult result,
            @RequestParam(value = "files", required = false) List<MultipartFile> files,
            Model model,
            Authentication auth) {

        if (result.hasErrors()) {
            model.addAttribute("employees", userService.getAllEmployees());
            model.addAttribute("projects", projectService.getAllProject());
            return "assignment/add-assignment";
        }

        try {
            assignmentService.saveAssignment(dto, auth.getName(), files);
            return "redirect:/assignment/list?success=saved";
        } catch (Exception e) {
            model.addAttribute("error", "Something went wrong: " + e.getMessage());
            model.addAttribute("employees", userService.getAllEmployees());
            model.addAttribute("projects", projectService.getAllProject());
            return "assignment/add-assignment";
        }
    }



    @GetMapping("/view/{id}")
    public String viewAssignment(@PathVariable Long id, Model model, Authentication auth) {

        AssignmentDto assignmentDto = assignmentService.getAssignmentById(id);

        if (assignmentDto == null) {
            model.addAttribute("message", "Assignment with ID " + id + " not found");
            return "error/404";   // ya jo bhi error page hai
        }

        //        Current Logged-in User
        User loggedInUser = userRepository.findByUsernameOrderByIdDesc(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        AssignmentDto assignment = assignmentService.getAssignmentById(id);


//        SECURITY CHECK
        boolean isAdmin = loggedInUser.getRole() == Role.ADMIN;
        boolean isOwner = assignment.getAssignedEmployeeId().equals(loggedInUser.getId());


        // Agar Admin nahi hai AND Owner bhi nahi hai -> Access Denied
        if (!isAdmin && !isOwner) {
            return "redirect:/assignment/list?error=unauthorized";
            // Ya ek custom error page return kar sakte ho
        }

        model.addAttribute("assignmentDto", assignmentDto);

        // Debug ke liye (production mein hata dena)
//        System.out.println("Assignment ID: " + id + " | Created By: " + assignmentDto.getCreatedBy());

        return "assignment/assignment-view";
    }



    @GetMapping("/edit/{id}")
    public String editAssignment(@PathVariable Long id,
                                 Authentication auth,
                                 Model model) {

        AssignmentDto dto = assignmentService.getAssignmentById(id);

        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));



        //        Current Logged-in User
        User loggedInUser = userRepository.findByUsernameOrderByIdDesc(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        AssignmentDto assignment = assignmentService.getAssignmentById(id);
//        SECURITY CHECK
        boolean isAnAdmin = loggedInUser.getRole() == Role.ADMIN;
        boolean isOwner = assignment.getAssignedEmployeeId().equals(loggedInUser.getId());

        // Agar Admin nahi hai AND Owner bhi nahi hai -> Access Denied
        if (!isAnAdmin && !isOwner) {
            return "redirect:/assignment/list?error=unauthorized";
            // Ya ek custom error page return kar sakte ho
        }


        model.addAttribute("employees", userService.getAllEmployees());
        model.addAttribute("assignment", dto);
        model.addAttribute("isAdmin", isAdmin);



        return "assignment/assignment-edit";
    }


    @PostMapping("/update")
    public String updateAssignment(
            @ModelAttribute("assignment") Assignment assignment,
            @RequestParam(value = "files", required = false) List<MultipartFile> files,
            Authentication auth, Model model) {

        try {
            // Convert Entity to DTO or pass entity directly.
            // Since your service takes DTO, I'll assume you map it.
            AssignmentDto dto = new AssignmentDto();
            BeanUtils.copyProperties(assignment, dto);

            // Note: In your service, you are using AssignmentDto.
            // Ensure files are passed to the service.
            assignmentService.updateAssignmentWithFiles(dto, auth.getName(), true, files);

            return "redirect:/assignment/list?success=updated";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "assignment/assignment-edit";
        }
    }




    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteAssignment(@PathVariable Long id) {

        try {

            assignmentService.deleteAssignment(id);

            return ResponseEntity.ok().build();

        } catch (Exception e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

//    Inline for progress bar and isAccepted:

    // Progress update
    @PostMapping("/update-progress")
    @ResponseBody
    public ResponseEntity<?> updateProgress(@RequestParam Long id,
                                            @RequestParam Integer progress,
                                            Authentication auth) {
        try {
            Assignment a = assignmentRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Not found"));
            a.setProgress(progress);
            assignmentRepository.save(a);


            // 🔥 Notification Logic
            String username = auth.getName(); // jisne update kiya

            List<User> admins = userRepository.findAllByRole(Role.ADMIN);

            for (User admin : admins) {
                notificationService.send(
                        admin.getUsername(),
                        "Progress Updated",
                        username + " - has updated assignment progress to " + progress + "%",
                        "ASSIGNMENT",
                        "/assignment/view/" + a.getId()
                );
            }




            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error");
        }
    }

    // isAccepted update
    @PostMapping("/update-accepted")
    @ResponseBody
    public ResponseEntity<?> updateAccepted(@RequestParam Long id,
                                            @RequestParam String accepted) {
        try {
            Assignment a = assignmentRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Not found"));
            a.setIsAccepted(accepted);
            // acceptedAt set karo agar ACCEPTED hua
            if ("ACCEPTED".equals(accepted)) {
                a.setAcceptedAt(java.time.LocalDateTime.now());
            }
            assignmentRepository.save(a);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error");
        }
    }

//    Inline Status


        @PutMapping("/update-status/{id}")
        public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                              @RequestBody Map<String, String> request) {

            String status = request.get("status");
            assignmentService.updateStatus(id, status);

            return ResponseEntity.ok("Status updated successfully");
        }





}
