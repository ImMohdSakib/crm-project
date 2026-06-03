package com.sakib.crm.controller;

import com.sakib.crm.dto.AssignmentDto;
import com.sakib.crm.dto.ProjectDto;
import com.sakib.crm.repository.ProjectRepository;
import com.sakib.crm.service.ClientService;
import com.sakib.crm.service.ProjectService;
import com.sakib.crm.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/project")
public class ProjectController {

    @Autowired
    private ProjectService projectService;
    @Autowired
    private ClientService clientService;
    @Autowired
    private ProjectRepository projectRepository;






    @GetMapping("/list")
    public String listProject() {
        {
            return "project/project-list";
        }
    }


    @GetMapping("/api")
    @ResponseBody
    public List<ProjectDto> getProjectApi(Authentication auth) {

        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));


            return projectService.getAllProject();
    }


    // ClientController mein add karo
    @GetMapping("/add")
    public String addProjecttForm(Model model, Authentication auth) {
        model.addAttribute("projectDto", new ProjectDto());
        model.addAttribute("clients", clientService.getAllClients());   // employees dropdown ke liye
        return "project/add-project";
    }


    @PostMapping("/save")
    public String saveProject(@Valid @ModelAttribute("projectDto") ProjectDto dto,
                                 BindingResult result,
                                 Model model,
                                 Authentication auth) {

        if (result.hasErrors()) {
            model.addAttribute("clients", clientService.getAllClients());
            return "project/add-project";   // error ke saath same page
        }

        try {
            projectService.saveProject(dto, auth.getName());
            return "redirect:/project/list";
        } catch (Exception e) {
            model.addAttribute("error", "Something went wrong: " + e.getMessage());
            model.addAttribute("clients", clientService.getAllClients());
            return "project/add-project";
        }
    }

    @PostMapping("/update-status")
    @ResponseBody
    public ResponseEntity<?> updateStatus(@RequestParam Long id,
                                          @RequestParam String status) {
        try {
            projectService.updateProjectStatus(id, status);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating status");
        }
    }


    @GetMapping("/view/{id}")
    public String viewProject(@PathVariable Long id, Model model) {

        ProjectDto projectDto = projectService.getProjectById(id);

        if (projectDto == null) {
            model.addAttribute("message", "Project with ID " + id + " not found");
            return "error/404";   // ya jo bhi error page hai
        }

        model.addAttribute("projectDto", projectDto);

        // Debug ke liye (production mein hata dena)
//        System.out.println("Assignment ID: " + id + " | Created By: " + assignmentDto.getCreatedBy());

        return "project/project-view";
    }



    @GetMapping("/edit/{id}")
    public String editProject(@PathVariable Long id,
                                 Authentication auth,
                                 Model model) {

        ProjectDto dto = projectService.getProjectById(id);

        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        model.addAttribute("clients", clientService.getAllClients());
        model.addAttribute("project", dto);
        model.addAttribute("isAdmin", isAdmin);

        return "project/project-edit";
    }



    @PostMapping("/update")
    public String updateProject(@ModelAttribute ProjectDto dto,
                               Authentication auth, RedirectAttributes redirectAttributes) {

        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        projectService.updateProject(dto, auth.getName(), isAdmin);
        redirectAttributes.addFlashAttribute("successMessage", "Project updated successfully!");


        return "redirect:/project/list";
    }


    @GetMapping("/delete/{id}")
    public String deleteProject(@PathVariable Long id) {
        projectRepository.deleteById(id);
        return "redirect:/project/list?deleted=true";
    }





}
