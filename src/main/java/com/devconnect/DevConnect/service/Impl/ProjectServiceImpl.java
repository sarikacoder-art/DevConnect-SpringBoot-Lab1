package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ProjectResponseDTO> getProjectById(Long id) {
        return projectRepository.findById(id)
                .map(ProjectResponseDTO::from);
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findBySkillName(skill)
                .stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (!developerRepository.existsById(id)) {
            return null;
        }

        Map<Long, Project> projects = new LinkedHashMap<>();

        List<Project> ownedProjects = projectRepository.findByOwnerDeveloperId(id);

        List<Project> memberProjects = projectRepository.findByMemberDeveloperId(id);

        for (Project project : ownedProjects) {
            projects.put(project.getProjectId(), project);
        }

        for (Project project : memberProjects) {
            projects.putIfAbsent(project.getProjectId(), project);
        }

        return projects.values()
                .stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO createProjectRequestDTO) {

        Developer owner = developerRepository.findById(createProjectRequestDTO.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found"));

        Project newProject = new Project();
        newProject.setProjectTitle(createProjectRequestDTO.getProjectTitle());
        newProject.setDescription(createProjectRequestDTO.getDescription());
        newProject.setGithubUrl(createProjectRequestDTO.getGithubUrl());
        newProject.setOwner(owner);

        if (createProjectRequestDTO.getTechStackSkillIds() != null
                && !createProjectRequestDTO.getTechStackSkillIds().isEmpty()) {

            List<Skill> skills = skillRepository.findAllById(
                    createProjectRequestDTO.getTechStackSkillIds());

            if (skills.size() != createProjectRequestDTO.getTechStackSkillIds().stream().distinct().count()) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "One or more skills not found");
            }

            newProject.setTechStack(skills);
        }

        Project savedProject = projectRepository.save(newProject);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO updateProjectRequestDTO) {
        Project existingProject = projectRepository.findById(id)
                .orElse(null);

        if (existingProject == null) {
            return null;
        }

        // Update all fields (full update - PUT)
        existingProject.setProjectTitle(updateProjectRequestDTO.getProjectTitle());
        existingProject.setDescription(updateProjectRequestDTO.getDescription());
        existingProject.setGithubUrl(updateProjectRequestDTO.getGithubUrl());

        // Update tech stack - replace entirely
        if (updateProjectRequestDTO.getTechStackSkillIds() != null) {

            List<Skill> skills = skillRepository.findAllById(
                    updateProjectRequestDTO.getTechStackSkillIds());

            if (skills.size() != updateProjectRequestDTO.getTechStackSkillIds().stream().distinct().count()) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "One or more skills not found");
            }

            existingProject.setTechStack(skills);
        }

        Project savedProject = projectRepository.save(existingProject);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO patchProjectRequestDTO) {
        Project existingProject = projectRepository.findById(id)
                .orElse(null);

        if (existingProject == null) {
            return null;
        }

        // Update only non-null fields (partial update - PATCH)
        if (patchProjectRequestDTO.getProjectTitle() != null) {
            existingProject.setProjectTitle(patchProjectRequestDTO.getProjectTitle());
        }
        if (patchProjectRequestDTO.getDescription() != null) {
            existingProject.setDescription(patchProjectRequestDTO.getDescription());
        }
        if (patchProjectRequestDTO.getGithubUrl() != null) {
            existingProject.setGithubUrl(patchProjectRequestDTO.getGithubUrl());
        }

        // Handle tech stack - if provided, replace entirely
        if (patchProjectRequestDTO.getTechStackSkillIds() != null) {

            List<Skill> skills = skillRepository.findAllById(
                    patchProjectRequestDTO.getTechStackSkillIds());

            if (skills.size() != patchProjectRequestDTO.getTechStackSkillIds().stream().distinct().count()) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "One or more skills not found");
            }

            existingProject.setTechStack(skills);
        }

        Project savedProject = projectRepository.save(existingProject);
        return ProjectResponseDTO.from(savedProject);
    }
}