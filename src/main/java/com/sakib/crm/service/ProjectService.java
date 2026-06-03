package com.sakib.crm.service;


import com.sakib.crm.dto.AssignmentDto;
import com.sakib.crm.dto.ProjectDto;

import java.util.List;

public interface ProjectService {
    List<ProjectDto> getAllProject();
//    List<ProjectDto> getProjectByEmployee(String username);
void saveProject(ProjectDto dto, String username);
    void updateProjectStatus(Long id, String status);
    ProjectDto getProjectById(Long id);
    void updateProject(ProjectDto dto, String loggedInUsername, boolean isAdmin);


}
