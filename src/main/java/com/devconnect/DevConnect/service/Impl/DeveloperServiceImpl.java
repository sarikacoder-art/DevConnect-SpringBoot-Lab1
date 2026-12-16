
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

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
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

    // CREATE DEVELOPER
    @Override
    public DeveloperResponseDTO createDeveloper(
            CreateDeveloperRequestDTO createDeveloperRequestDTO) {

        if (developerRepository.existsByEmailOrPhoneNumber(
                createDeveloperRequestDTO.getEmail(),
                createDeveloperRequestDTO.getPhoneNumber())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email or phone number already exists");
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(createDeveloperRequestDTO.getName());
        newDeveloper.setEmail(createDeveloperRequestDTO.getEmail());
        newDeveloper.setPhoneNumber(createDeveloperRequestDTO.getPhoneNumber());
        newDeveloper.setBio(createDeveloperRequestDTO.getBio());
        newDeveloper.setLinkedInURL(createDeveloperRequestDTO.getLinkedInUrl());
        newDeveloper.setGitHubURL(createDeveloperRequestDTO.getGithubUrl());
        newDeveloper.setYearsOfExperience(
                createDeveloperRequestDTO.getYearsOfExperience());

        if (createDeveloperRequestDTO.getSkillIds() != null
                && !createDeveloperRequestDTO.getSkillIds().isEmpty()) {

            List<Skill> skills = skillRepository.findAllById(
                    createDeveloperRequestDTO.getSkillIds());

            if (skills.size() != createDeveloperRequestDTO.getSkillIds()
                    .stream().distinct().count()) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "One or more skills not found");
            }

            newDeveloper.addSkills(skills);
        }

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    // FULL UPDATE - PUT
    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(
            Long developerId,
            UpdateDeveloperRequestDTO updateDeveloperRequestDTO) {

        Developer existingDeveloper = developerRepository.findById(developerId)
                .orElse(null);

        if (existingDeveloper == null) {
            return null;
        }

        // Check duplicate email, excluding current developer
        Optional<Developer> duplicateByEmail =
                developerRepository.findByEmail(
                        updateDeveloperRequestDTO.getEmail());

        if (duplicateByEmail.isPresent()
                && !duplicateByEmail.get().getDeveloperId().equals(developerId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists");
        }

        // Check duplicate phone, excluding current developer
        Optional<Developer> duplicateByPhone =
                developerRepository.findByPhoneNumber(
                        updateDeveloperRequestDTO.getPhoneNumber());

        if (duplicateByPhone.isPresent()
                && !duplicateByPhone.get().getDeveloperId().equals(developerId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phone number already exists");
        }

        // Update all permitted fields
        existingDeveloper.setName(updateDeveloperRequestDTO.getName());
        existingDeveloper.setEmail(updateDeveloperRequestDTO.getEmail());
        existingDeveloper.setPhoneNumber(updateDeveloperRequestDTO.getPhoneNumber());
        existingDeveloper.setBio(updateDeveloperRequestDTO.getBio());
        existingDeveloper.setLinkedInURL(updateDeveloperRequestDTO.getLinkedInUrl());
        existingDeveloper.setGitHubURL(updateDeveloperRequestDTO.getGithubUrl());
        existingDeveloper.setYearsOfExperience(
                updateDeveloperRequestDTO.getYearsOfExperience());

        // Replace skills if provided
        if (updateDeveloperRequestDTO.getSkillIds() != null) {

            List<Skill> skills = skillRepository.findAllById(
                    updateDeveloperRequestDTO.getSkillIds());

            if (skills.size() != updateDeveloperRequestDTO.getSkillIds()
                    .stream().distinct().count()) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "One or more skills not found");
            }

            existingDeveloper.getSkills().clear();
            existingDeveloper.addSkills(skills);
        }

        Developer savedDeveloper = developerRepository.save(existingDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    // PARTIAL UPDATE - PATCH
    @Override
    @Transactional
    public DeveloperResponseDTO patchDeveloper(
            Long developerId,
            PatchDeveloperRequestDTO patchDeveloperRequestDTO) {

        Developer existingDeveloper = developerRepository.findById(developerId)
                .orElse(null);

        if (existingDeveloper == null) {
            return null;
        }

        // Update email only if provided
        if (patchDeveloperRequestDTO.getEmail() != null) {

            Optional<Developer> duplicateByEmail =
                    developerRepository.findByEmail(
                            patchDeveloperRequestDTO.getEmail());

            if (duplicateByEmail.isPresent()
                    && !duplicateByEmail.get().getDeveloperId().equals(developerId)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already exists");
            }

            existingDeveloper.setEmail(patchDeveloperRequestDTO.getEmail());
        }

        // Update phone only if provided
        if (patchDeveloperRequestDTO.getPhoneNumber() != null) {

            Optional<Developer> duplicateByPhone =
                    developerRepository.findByPhoneNumber(
                            patchDeveloperRequestDTO.getPhoneNumber());

            if (duplicateByPhone.isPresent()
                    && !duplicateByPhone.get().getDeveloperId().equals(developerId)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Phone number already exists");
            }

            existingDeveloper.setPhoneNumber(
                    patchDeveloperRequestDTO.getPhoneNumber());
        }

        // Update other fields only if provided
        if (patchDeveloperRequestDTO.getName() != null) {
            existingDeveloper.setName(patchDeveloperRequestDTO.getName());
        }

        if (patchDeveloperRequestDTO.getBio() != null) {
            existingDeveloper.setBio(patchDeveloperRequestDTO.getBio());
        }

        if (patchDeveloperRequestDTO.getGithubUrl() != null) {
            existingDeveloper.setGitHubURL(
                    patchDeveloperRequestDTO.getGithubUrl());
        }

        if (patchDeveloperRequestDTO.getLinkedInUrl() != null) {
            existingDeveloper.setLinkedInURL(
                    patchDeveloperRequestDTO.getLinkedInUrl());
        }

        if (patchDeveloperRequestDTO.getYearsOfExperience() != null) {
            existingDeveloper.setYearsOfExperience(
                    patchDeveloperRequestDTO.getYearsOfExperience());
        }

        // Replace skills only if skillIds is provided
        if (patchDeveloperRequestDTO.getSkillIds() != null) {

            List<Skill> skills = skillRepository.findAllById(
                    patchDeveloperRequestDTO.getSkillIds());

            if (skills.size() != patchDeveloperRequestDTO.getSkillIds()
                    .stream().distinct().count()) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "One or more skills not found");
            }

            existingDeveloper.getSkills().clear();
            existingDeveloper.addSkills(skills);
        }

        Developer savedDeveloper = developerRepository.save(existingDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }
}
