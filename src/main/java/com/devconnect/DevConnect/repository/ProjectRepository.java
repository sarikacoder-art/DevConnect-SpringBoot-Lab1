package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Inherited from JpaRepository:
    // Project save(Project project)
    // Optional<Project> findById(Long id)
    // List<Project> findAll()
    // void deleteById(Long id)
    // boolean existsById(Long id)
    // long count()

    /**
     * Custom JPQL query for skill-based project search.
     * Joins on the techStack collection and filters by skill name (case insensitive).
     * Uses DISTINCT to avoid duplicate projects when a project has multiple matching skills.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findBySkillName(@Param("skillName") String skillName);

    /**
     * Find projects by developer ID (owner).
     * Uses the owner relationship defined in the Project entity.
     */
    @Query("SELECT DISTINCT p FROM Project p WHERE p.owner.developerId = :developerId")
    List<Project> findByOwnerDeveloperId(@Param("developerId") Long developerId);

    /**
     * Find projects where developer is a member (via ProjectMember relationship).
     * This includes both owned projects and projects where developer is a member.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.members pm WHERE pm.developer.developerId = :developerId")
    List<Project> findByMemberDeveloperId(@Param("developerId") Long developerId);
}