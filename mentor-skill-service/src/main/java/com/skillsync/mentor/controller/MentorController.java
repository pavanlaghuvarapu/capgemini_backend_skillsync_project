package com.skillsync.mentor.controller;

import com.skillsync.mentor.dto.MentorDtos.Request.MentorApplyRequest;
import com.skillsync.mentor.dto.MentorDtos.Response.*;
import com.skillsync.mentor.service.MentorService;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mentors")
@Tag(name = "Mentors", description = "Mentor application, approval and discovery")
public class MentorController {
	private final MentorService service;

	public MentorController(MentorService service) {
		this.service = service;
	}

	@Operation(summary = "Apply to become a mentor", description = "A learner submits a mentor application. Email is taken from the JWT and is never accepted from the request body.")
	@PostMapping("/apply")
	@PreAuthorize("hasRole('LEARNER')")
	public ResponseEntity<MentorApplicationResponse> apply(@Valid @RequestBody MentorApplyRequest request) {
		return ResponseEntity.ok(service.apply(request));
	}

	@Operation(summary = "Find approved mentors", description = "Returns a paginated directory of approved mentors, optionally filtered by skill.")
	@GetMapping
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<Page<MentorResponse>> getAll(@RequestParam(required = false) String skill,
			Pageable pageable) {
		return ResponseEntity.ok(service.getApprovedMentors(skill, pageable));
	}

	@Operation(summary = "Approve mentor application", description = "Admin approves a pending application and promotes the applicant to ROLE_MENTOR.")
	@PutMapping("/applications/{id}/approve")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<MentorApplicationResponse> approve(@PathVariable Long id) {
		
		  System.out.println("===== APPROVE METHOD REACHED =====");
		return ResponseEntity.ok(service.approve(id));
	}
}
