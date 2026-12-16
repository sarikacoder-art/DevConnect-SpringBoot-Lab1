package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<DeveloperResponseDTO> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId)
                .map(DeveloperResponseDTO::from);
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.findBySkillName(skill)
                .stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO createDeveloperRequestDTO) {

        if (developerRepository.existsByEmailOrPhoneNumber(
                createDeveloperRequestDTO.getEmail(), createDeveloperRequestDTO.getPhoneNumber())) {
            return null;
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(createDeveloperRequestDTO.getName());
        newDeveloper.setEmail(createDeveloperRequestDTO.getEmail());
        newDeveloper.setPhoneNumber(createDeveloperRequestDTO.getPhoneNumber());
        newDeveloper.setBio(createDeveloperRequestDTO.getBio());
        newDeveloper.setLinkedInURL(createDeveloperRequestDTO.getLinkedInUrl());
        newDeveloper.setGitHubURL(createDeveloperRequestDTO.getGithubUrl());
        newDeveloper.setYearsOfExperience(createDeveloperRequestDTO.getYearsOfExperience());

        // Handle skills
        if (createDeveloperRequestDTO.getSkillIds() != null && !createDeveloperRequestDTO.getSkillIds().isEmpty()) {
            List<Skill> skills = skillRepository.findAllById(createDeveloperRequestDTO.getSkillIds());
            newDeveloper.addSkills(skills);
        }

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, UpdateDeveloperRequestDTO updateDeveloperRequestDTO) {
        Developer existingDeveloper = developerRepository.findById(developerId)
                .orElse(null);

        if (existingDeveloper == null) {
            return null;
        }

        // Check for duplicate email (excluding current developer)
        Optional<Developer> duplicateByEmail = developerRepository.findByEmail(updateDeveloperRequestDTO.getEmail());
        if (duplicateByEmail.isPresent() && !duplicateByEmail.get().getDeveloperId().equals(developerId)) {
            return null; // Conflict
        }

        // Check for duplicate phone (excluding current developer)
        Optional<Developer> duplicateByPhone = developerRepository.findByPhoneNumber(updateDeveloperRequestDTO.getPhoneNumber());
        if (duplicateByPhone.isPresent() && !duplicateByPhone.get().getDeveloperId().equals(developerId)) {
            return null; // Conflict
        }

        // Update all fields (full update - PUT)
        existingDeveloper.setName(updateDeveloperRequestDTO.getName());
        existingDeveloper.setEmail(updateDeveloperRequestDTO.getEmail());
        existingDeveloper.setPhoneNumber(updateDeveloperRequestDTO.getPhoneNumber());
        existingDeveloper.setBio(updateDeveloperRequestDTO.getBio());
        existingDeveloper.setLinkedInURL(updateDeveloperRequestDTO.getLinkedInUrl());
        existingDeveloper.setGitHubURL(updateDeveloperRequestDTO.getGithubUrl());
        existingDeveloper.setYearsOfExperience(updateDeveloperRequestDTO.getYearsOfExperience());

        // Update skills - replace entirely
        if (updateDeveloperRequestDTO.getSkillIds() != null) {
            existingDeveloper.getSkills().clear();
            if (!updateDeveloperRequestDTO.getSkillIds().isEmpty()) {
                List<Skill> skills = skillRepository.findAllById(updateDeveloperRequestDTO.getSkillIds());
                existingDeveloper.addSkills(skills);
            }
        }

        Developer savedDeveloper = developerRepository.save(existingDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO patchDeveloper(Long developerId, PatchDeveloperRequestDTO patchDeveloperRequestDTO) {
        Developer existingDeveloper = developerRepository.findById(developerId)
                .orElse(null);

        if (existingDeveloper == null) {
            return null;
        }

        // Check for duplicate email if email is being changed
        if (patchDeveloperRequestDTO.getEmail() != null &&
                !existingDeveloper.getEmail().equals(patchDeveloperRequestDTO.getEmail())) {
            Optional<Developer> duplicateByEmail = developerRepository.findByEmail(patchDeveloperRequestDTO.getEmail());
            if (duplicateByEmail.isPresent()) {
                return null; // Conflict
            }
            existingDeveloper.setEmail(patchDeveloperRequestDTO.getEmail());
        }

        // Check for duplicate phone if phone is being changed
        if (patchDeveloperRequestDTO.getPhoneNumber() != null &&
                !existingDeveloper.getPhoneNumber().equals(patchDeveloperRequestDTO.getPhoneNumber())) {
            Optional<Developer> duplicateByPhone = developerRepository.findByPhoneNumber(patchDeveloperRequestDTO.getPhoneNumber());
            if (duplicateByPhone.isPresent()) {
                return null; // Conflict
            }
            existingDeveloper.setPhoneNumber(patchDeveloperRequestDTO.getPhoneNumber());
        }

        // Update only non-null fields (partial update - PATCH)
        if (patchDeveloperRequestDTO.getName() != null) {
            existingDeveloper.setName(patchDeveloperRequestDTO.getName());
        }
        if (patchDeveloperRequestDTO.getBio() != null) {
            existingDeveloper.setBio(patchDeveloperRequestDTO.getBio());
        }
        if (patchDeveloperRequestDTO.getGithubUrl() != null) {
            existingDeveloper.setGitHubURL(patchDeveloperRequestDTO.getGithubUrl());
        }
        if (patchDeveloperRequestDTO.getLinkedInUrl() != null) {
            existingDeveloper.setLinkedInURL(patchDeveloperRequestDTO.getLinkedInUrl());
        }
        if (patchDeveloperRequestDTO.getYearsOfExperience() != null) {
            existingDeveloper.setYearsOfExperience(patchDeveloperRequestDTO.getYearsOfExperience());
        }

        // Handle skills - if provided, replace entirely (could also be additive, but spec says replace for PATCH)
        if (patchDeveloperRequestDTO.getSkillIds() != null) {
            existingDeveloper.getSkills().clear();
            if (!patchDeveloperRequestDTO.getSkillIds().isEmpty()) {
                List<Skill> skills = skillRepository.findAllById(patchDeveloperRequestDTO.getSkillIds());
                existingDeveloper.addSkills(skills);
            }
        }

        Developer savedDeveloper = developerRepository.save(existingDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }
}