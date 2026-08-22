package com.skillsync.mentor.repository;

import com.skillsync.mentor.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MentorApplicationRepository extends JpaRepository<MentorApplication,Long> {
    boolean existsByUserEmailAndStatus(String email, MentorApplicationStatus status);
    Optional<MentorApplication> findByUserEmailAndStatus(String email, MentorApplicationStatus status);
    Optional<MentorApplication> findTopByUserEmailOrderByCreatedAtDesc(String email);
    Page<MentorApplication> findByStatus(MentorApplicationStatus status, Pageable pageable);
    Page<MentorApplication> findByStatusAndSkills_NameContainingIgnoreCase(MentorApplicationStatus status, String skill, Pageable pageable);
}
