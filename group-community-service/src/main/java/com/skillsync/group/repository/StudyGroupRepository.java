package com.skillsync.group.repository;
import com.skillsync.group.entity.StudyGroup; import org.springframework.data.domain.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface StudyGroupRepository extends JpaRepository<StudyGroup,Long>{ Page<StudyGroup> findByTopicContainingIgnoreCase(String topic,Pageable pageable); Page<StudyGroup> findByMemberEmailsContaining(String email,Pageable pageable); }
