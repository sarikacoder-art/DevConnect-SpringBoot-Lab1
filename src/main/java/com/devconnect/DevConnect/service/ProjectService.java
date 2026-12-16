package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;

import java.util.List;
import java.util.Optional;

public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    Optional<ProjectResponseDTO> getProjectById(Long id);

    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    List<ProjectResponseDTO> getProjectsByDeveloperId(Long id);

    ProjectResponseDTO createProject(CreateProjectRequestDTO createProjectRequestDTO);

    ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO updateProjectRequestDTO);

    ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO patchProjectRequestDTO);
}