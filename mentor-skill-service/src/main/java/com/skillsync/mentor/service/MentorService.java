package com.skillsync.mentor.service;

import com.skillsync.mentor.client.UserClient;
import com.skillsync.mentor.dto.MentorDtos.Request.MentorApplyRequest;
import com.skillsync.mentor.dto.MentorDtos.Response.MentorApplicationResponse;
import com.skillsync.mentor.dto.MentorDtos.Response.MentorResponse;
import com.skillsync.mentor.entity.MentorApplication;
import com.skillsync.mentor.entity.MentorApplicationStatus;
import com.skillsync.mentor.exception.BadRequestException;
import com.skillsync.mentor.exception.ResourceNotFoundException;
import com.skillsync.mentor.repository.MentorApplicationRepository;
import com.skillsync.mentor.repository.SkillRepository;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class MentorService {

	private final MentorApplicationRepository repository;
	private final ModelMapper mapper;
	private final UserClient userClient;
	private final SkillRepository skillRepository;

	public MentorService(MentorApplicationRepository repository, ModelMapper mapper, UserClient userClient,
			SkillRepository skillRepository) {

		this.repository = repository;
		this.mapper = mapper;
		this.userClient = userClient;
		this.skillRepository = skillRepository;
	}

	// =========================================================
	// APPLY TO BECOME MENTOR
	// =========================================================

	public MentorApplicationResponse apply(MentorApplyRequest request) {

		String email = currentEmail();

		// Prevent duplicate pending application
		if (repository.existsByUserEmailAndStatus(email, MentorApplicationStatus.PENDING)) {

			throw new BadRequestException("You already have a pending mentor application");
		}

		// Prevent already approved mentor from applying again
		if (repository.existsByUserEmailAndStatus(email, MentorApplicationStatus.APPROVED)) {

			throw new BadRequestException("You are already an approved mentor");
		}

		// Validate selected skills
		var skills = skillRepository.findAllById(request.getSkillIds());

		if (skills.size() != request.getSkillIds().size()) {

			throw new BadRequestException("One or more selected skills do not exist");
		}

		MentorApplication application = MentorApplication.builder().userEmail(email).skills(skills)
				.experience(request.getExperience()).availability(request.getAvailability())
				.status(MentorApplicationStatus.PENDING).build();

		MentorApplication saved = repository.save(application);

		return toApplication(saved);
	}

	// =========================================================
	// GET APPROVED MENTORS
	// =========================================================

	public Page<MentorResponse> getApprovedMentors(String skill, Pageable pageable) {

		Page<MentorApplication> page;

		if (skill == null || skill.isBlank()) {

			page = repository.findByStatus(MentorApplicationStatus.APPROVED, pageable);

		} else {

			page = repository.findByStatusAndSkills_NameContainingIgnoreCase(MentorApplicationStatus.APPROVED, skill,
					pageable);
		}

		return page.map(this::toMentor);
	}

	public MentorApplicationResponse approve(Long id) {

		System.out.println("===== SERVICE APPROVE START =====");

		MentorApplication application = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Mentor application not found with id: " + id));

		System.out.println("APPLICATION ID : " + application.getId());

		System.out.println("USER EMAIL : " + application.getUserEmail());

		System.out.println("CURRENT STATUS : " + application.getStatus());

		// Only PENDING applications can be approved
		if (application.getStatus() != MentorApplicationStatus.PENDING) {

			throw new BadRequestException("Only pending mentor applications can be approved");
		}

		/*
		 * First promote the user.
		 *
		 * If this call fails, the application remains PENDING. This prevents an
		 * inconsistent state where:
		 *
		 * application = APPROVED user role = LEARNER
		 *
		 */
		try {

			System.out.println("CALLING USER AUTH SERVICE...");

			userClient.updateUserRole(application.getUserEmail(), "ROLE_MENTOR");

			System.out.println("USER ROLE UPDATED SUCCESSFULLY");

		} catch (Exception ex) {

			System.err.println("FAILED TO UPDATE USER ROLE");

			ex.printStackTrace();

			throw new BadRequestException("Unable to promote user to mentor. " + "Please try again later.");
		}

		// Only approve after role promotion succeeds
		application.setStatus(MentorApplicationStatus.APPROVED);

		MentorApplication saved = repository.save(application);

		System.out.println("MENTOR APPLICATION APPROVED");

		return toApplication(saved);
	}

	// =========================================================
	// INTERNAL MENTOR LOOKUP
	//
	// Used by other services through Feign.
	// Identity = email.
	// =========================================================

	public MentorResponse getApprovedMentor(String email) {

		MentorApplication application = repository.findByUserEmailAndStatus(email, MentorApplicationStatus.APPROVED)
				.orElseThrow(() -> new ResourceNotFoundException("Approved mentor not found"));

		return toMentor(application);
	}

	// =========================================================
	// INTERNAL RATING UPDATE
	// =========================================================

	public void addRating(String email, Double rating) {

		MentorApplication mentor = repository.findByUserEmailAndStatus(email, MentorApplicationStatus.APPROVED)
				.orElseThrow(() -> new ResourceNotFoundException("Approved mentor not found"));

		int totalReviews = mentor.getTotalReviews();

		double averageRating = mentor.getAverageRating();

		double newAverage = ((averageRating * totalReviews) + rating) / (totalReviews + 1);

		mentor.setAverageRating(newAverage);

		mentor.setTotalReviews(totalReviews + 1);

		repository.save(mentor);
	}

	// =========================================================
	// ENTITY -> MENTOR RESPONSE
	// =========================================================

	private MentorResponse toMentor(MentorApplication entity) {

		MentorResponse response = mapper.map(entity, MentorResponse.class);

		response.setSkills(entity.getSkills().stream()
				.map(skill -> mapper.map(skill, com.skillsync.mentor.dto.MentorDtos.Response.SkillSummary.class))
				.toList());

		return response;
	}

	// =========================================================
	// ENTITY -> APPLICATION RESPONSE
	// =========================================================

	private MentorApplicationResponse toApplication(MentorApplication entity) {

		MentorApplicationResponse response = mapper.map(entity, MentorApplicationResponse.class);

		response.setApplicationId(entity.getId());

		response.setSkills(entity.getSkills().stream()
				.map(skill -> mapper.map(skill, com.skillsync.mentor.dto.MentorDtos.Response.SkillSummary.class))
				.toList());

		return response;
	}

	// =========================================================
	// CURRENT AUTHENTICATED USER EMAIL
	// =========================================================

	private String currentEmail() {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {

			throw new AccessDeniedException("Authenticated user not found");
		}

		return authentication.getName();
	}
}