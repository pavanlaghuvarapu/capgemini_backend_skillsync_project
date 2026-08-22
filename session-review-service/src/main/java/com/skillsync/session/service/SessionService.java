package com.skillsync.session.service;

import com.skillsync.session.client.MentorClient;
import com.skillsync.session.dto.SessionDtos.Request.*;
import com.skillsync.session.dto.SessionDtos.Response.SessionResponse;
import com.skillsync.session.entity.*;
import com.skillsync.session.exception.*;
import com.skillsync.session.messaging.*;
import com.skillsync.session.repository.SessionRepository;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class SessionService {

	private final SessionRepository repo;
	private final ModelMapper mapper;
	private final SessionEventProducer producer;
	private final MentorClient mentorClient;

	public SessionService(SessionRepository repo, ModelMapper mapper, SessionEventProducer producer,
			MentorClient mentorClient) {

		this.repo = repo;
		this.mapper = mapper;
		this.producer = producer;
		this.mentorClient = mentorClient;
	}

	// BOOK SESSION
	@PreAuthorize("hasRole('LEARNER')")
	public SessionResponse create(SessionRequest request) {

		String learner = currentEmail();
		String mentor = request.getMentorEmail();

		if (learner.equalsIgnoreCase(mentor)) {
			throw new BadRequestException("A learner cannot book a session with themselves");
		}

		mentorClient.getApprovedMentor(mentor);

		Session s = Session.builder().learnerEmail(learner).mentorEmail(mentor).topic(request.getTopic())
				.description(request.getDescription()).scheduledAt(request.getScheduledAt())
				.durationMinutes(request.getDurationMinutes() == null ? 60 : request.getDurationMinutes())
				.status(SessionStatus.PENDING).build();

		Session saved = repo.save(s);

		// Existing SESSION_CREATED routing key
		producer.publishSessionCreated(SessionEvent.builder().eventId(java.util.UUID.randomUUID())
				.sessionId(saved.getId()).learnerEmail(saved.getLearnerEmail()).mentorEmail(saved.getMentorEmail())
				.topic(saved.getTopic()).scheduledAt(saved.getScheduledAt()).eventType("SESSION_CREATED").build());

		return response(saved);
	}

	// GET MY SESSIONS
	public Page<SessionResponse> getMySessions(Pageable pageable) {

		String email = currentEmail();

		return repo.findByLearnerEmailOrMentorEmail(email, email, pageable).map(this::response);
	}

	// UPDATE SESSION STATUS
	@PreAuthorize("hasRole('MENTOR')")
	public SessionResponse updateStatus(Long id, SessionStatusUpdateRequest request) {

		Session s = find(id);

		String email = currentEmail();

		if (!s.getMentorEmail().equalsIgnoreCase(email)) {
			throw new AccessDeniedException("Only the assigned mentor can change this session status");
		}

		SessionStatus next = parse(request.getStatus());

		if (!valid(s.getStatus(), next)) {
			throw new BadRequestException("Invalid status transition from " + s.getStatus() + " to " + next);
		}

		if (next == SessionStatus.REJECTED
				&& (request.getRejectionReason() == null || request.getRejectionReason().isBlank())) {

			throw new BadRequestException("Rejection reason is required");
		}

		// Update database
		s.setStatus(next);

		if (next == SessionStatus.REJECTED) {
			s.setRejectionReason(request.getRejectionReason());
		}
		Session saved = repo.save(s);


		// PUBLISH EXISTING RABBITMQ EVENTS
		SessionEvent event = SessionEvent.builder().eventId(java.util.UUID.randomUUID()).sessionId(saved.getId())
				.learnerEmail(saved.getLearnerEmail()).mentorEmail(saved.getMentorEmail()).topic(saved.getTopic())
				.scheduledAt(saved.getScheduledAt()).eventType("SESSION_" + next.name()).build();

		// ACCEPTED
		if (next == SessionStatus.ACCEPTED) {

			producer.publishSessionAccepted(event);
		}
		// REJECTED
		else if (next == SessionStatus.REJECTED) {

			producer.publishSessionRejected(event);
		}
		// COMPLETED
		else if (next == SessionStatus.COMPLETED) {

			producer.publishSessionCompleted(event);
		}
		return response(saved);
	}

	// FIND SESSION
	private Session find(Long id) {

		return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Session not found"));
	}

	// PARSE STATUS
	private SessionStatus parse(String v) {

		try {

			return SessionStatus.valueOf(v.toUpperCase());

		} catch (Exception e) {

			throw new BadRequestException("Invalid session status");
		}
	}

	// VALID STATUS TRANSITIONS
	private boolean valid(SessionStatus c, SessionStatus n) {

		return c == SessionStatus.PENDING && (n == SessionStatus.ACCEPTED || n == SessionStatus.REJECTED)

				|| c == SessionStatus.ACCEPTED && n == SessionStatus.COMPLETED;
	}

	// RESPONSE
	private SessionResponse response(Session s) {

		return mapper.map(s, SessionResponse.class);
	}

	
	// CURRENT USER
	private String currentEmail() {

		Authentication a = SecurityContextHolder.getContext().getAuthentication();

		if (a == null || a.getName() == null) {

			throw new AccessDeniedException("Authenticated user not found");
		}

		return a.getName();
	}
}