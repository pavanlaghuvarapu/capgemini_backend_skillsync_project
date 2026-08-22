package com.skillsync.mentor.controller;

import com.skillsync.mentor.dto.MentorDtos.Response.MentorResponse;
import com.skillsync.mentor.service.MentorService;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@Hidden
@RequestMapping("/internal/mentors")
public class InternalMentorController {
	private final MentorService service;

	public InternalMentorController(MentorService service) {
		this.service = service;
	}

	@GetMapping("/approved")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<MentorResponse> getApproved(@RequestParam String email) {
		return ResponseEntity.ok(service.getApprovedMentor(email));
	}

	@PutMapping("/rating")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<Void> addRating(@RequestParam String email, @RequestParam Double rating) {
		service.addRating(email, rating);
		return ResponseEntity.noContent().build();
	}
}
