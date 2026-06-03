package com.sakib.crm.service.impl;

import com.sakib.crm.dto.AssignmentDto;
import com.sakib.crm.dto.ProjectDto;
import com.sakib.crm.entity.Assignment;
import com.sakib.crm.entity.Client;
import com.sakib.crm.entity.Project;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.ClientRepository;
import com.sakib.crm.repository.ProjectRepository;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ClientRepository clientRepository;


    private ProjectDto mapToDto(Project project) {

        ProjectDto dto = new ProjectDto();

        dto.setId(project.getId());
//        dto.setProjectId(project.getProjectId());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus());
        dto.setDeadline(project.getDeadline());
//        dto.setActive(project.isActive());
        dto.setStartFrom(project.getStartFrom());

        dto.setProject_name(project.getProject_name());
        dto.setBudget(project.getBudget());


//        dto.setCreatedBy(project.getCreatedBy());
        dto.setCreatedAt(project.getCreatedAt());


//      assignedEmployeeId bhi set karo — edit form ke liye zaroori hai
        if (project.getClientId() != null) {
            dto.setClientId(project.getClientId().getId());
            dto.setClient_Name(project.getClientId().getName());
        }

        return dto;
    }




    @Override
    public List<ProjectDto> getAllProject() {
        return projectRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::mapToDto)   // 👈 IMPORTANT
                .toList();
    }



    @Override
    public void saveProject(ProjectDto dto, String username) {

        // Client fetch karo by ID
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        Project project = Project.builder()   // Lombok @Builder use kar rahe ho to better
                .description(dto.getDescription())
                .status(dto.getStatus() != null ? dto.getStatus() : "PENDING")
                .deadline(dto.getDeadline())
                .startFrom(dto.getStartFrom())
                .project_name(dto.getProject_name())
                .clientId(client)
                .budget(dto.getBudget())
                .build();
       projectRepository.save(project);
    }

    @Override
    public void updateProjectStatus(Long id, String status) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found with id: " + id));

        project.setStatus(status);
        projectRepository.save(project);
    }



    @Override
    public ProjectDto getProjectById(Long id) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        return mapToDto(project);
    }


    @Override
    public void updateProject(ProjectDto dto, String loggedInUsername, boolean isAdmin) {

        Project project = projectRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Project not found with id: " + dto.getId()));


        // Client fetch karo by ID
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        project.setDescription(dto.getDescription());
        project.setStatus(dto.getStatus());
        project.setDeadline(dto.getDeadline());
        project.setStartFrom(dto.getStartFrom());
        project.setProject_name(dto.getProject_name());
        project.setBudget(dto.getBudget());
        project.setClientId(client);  // ← Client object, not Long



        projectRepository.save(project);
    }





}
