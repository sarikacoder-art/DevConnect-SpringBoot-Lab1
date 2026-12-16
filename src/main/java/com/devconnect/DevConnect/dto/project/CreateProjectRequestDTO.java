package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public class CreateProjectRequestDTO {

    @NotBlank(message = "Project title is required and must not be blank")
    @Size(min = 2, max = 200, message = "Project title must be between 2 and 200 characters")
    private String projectTitle;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    @NotNull(message = "Owner ID is required")
    private Long ownerId;

    @URL(message = "Please enter a valid GitHub URL")
    private String githubUrl;

    private List<Long> techStackSkillIds;

    public CreateProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<Long> getTechStackSkillIds() {
        return techStackSkillIds;
    }

    public void setTechStackSkillIds(List<Long> techStackSkillIds) {
        this.techStackSkillIds = techStackSkillIds;
    }
}