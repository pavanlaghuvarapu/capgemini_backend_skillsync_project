package com.skillsync.session.repository;
import com.skillsync.session.entity.Session; import org.springframework.data.domain.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface SessionRepository extends JpaRepository<Session,Long>{ Page<Session> findByLearnerEmailOrMentorEmail(String learnerEmail,String mentorEmail,Pageable pageable); }
