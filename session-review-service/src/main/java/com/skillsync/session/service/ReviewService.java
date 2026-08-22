package com.skillsync.session.service;

import com.skillsync.session.client.MentorClient;
import com.skillsync.session.dto.SessionDtos.Request.ReviewRequest;
import com.skillsync.session.dto.SessionDtos.Response.ReviewResponse;
import com.skillsync.session.entity.*;
import com.skillsync.session.exception.*;
import com.skillsync.session.repository.*;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {
	private final ReviewRepository reviews;
	private final SessionRepository sessions;
	private final ModelMapper mapper;
	private final MentorClient mentorClient;

	public ReviewService(ReviewRepository reviews, SessionRepository sessions, ModelMapper mapper,
			MentorClient mentorClient) {
		this.reviews = reviews;
		this.sessions = sessions;
		this.mapper = mapper;
		this.mentorClient = mentorClient;
	}

	//to create a review of completed session 
	public ReviewResponse create(ReviewRequest request) {
		String email = currentEmail();
		Session s = sessions.findById(request.getSessionId())
				.orElseThrow(() -> new ResourceNotFoundException("Session not found"));
		if (!s.getLearnerEmail().equalsIgnoreCase(email))
			throw new AccessDeniedException("Only the learner who booked the session can review it");
		if (s.getStatus() != SessionStatus.COMPLETED)
			throw new BadRequestException("A review can be submitted only after the session is completed");
		if (reviews.existsBySessionIdAndReviewerEmail(s.getId(), email))
			throw new BadRequestException("A review has already been submitted for this session");
		Review r = Review.builder().sessionId(s.getId()).reviewerEmail(email).mentorEmail(s.getMentorEmail())
				.rating(request.getRating()).comment(request.getComment()).build();
		Review saved = reviews.save(r);
		mentorClient.addRating(s.getMentorEmail(), request.getRating().doubleValue());
		return mapper.map(saved, ReviewResponse.class);
	}

	private String currentEmail() {
		Authentication a = SecurityContextHolder.getContext().getAuthentication();
		if (a == null || a.getName() == null)
			throw new AccessDeniedException("Authenticated user not found");
		return a.getName();
	}
}
