package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    // Inherited from JpaRepository:
    // Skill save(Skill skill)
    // Optional<Skill> findById(Long id)
    // List<Skill> findAll()
    // void deleteById(Long id)
    // boolean existsById(Long id)
    // long count()

    Optional<Skill> findByNameIgnoreCase(String name);

    List<Skill> findAllById(Iterable<Long> ids);
}