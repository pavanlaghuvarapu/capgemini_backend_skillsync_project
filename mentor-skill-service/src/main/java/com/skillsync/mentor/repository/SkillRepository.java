package com.skillsync.mentor.repository;

import com.skillsync.mentor.entity.Skill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    Page<Skill> findAll(Pageable pageable);
    boolean existsByName(String name);
}
