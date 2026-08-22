package com.skillsync.session.controller;

import com.skillsync.session.dto.SessionDtos.Request.*;
import com.skillsync.session.dto.SessionDtos.Response.SessionResponse;
import com.skillsync.session.service.SessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sessions")
@Tag(name = "Sessions", description = "Mentoring session booking and lifecycle")
public class SessionController {
	private final SessionService service;

	public SessionController(SessionService service) {
		this.service = service;
	}

	@Operation(summary = "Book a mentoring session", description = "A learner requests a session with an approved mentor. The learner identity comes from JWT; the selected mentor email comes from the request.")
	@PostMapping
	@PreAuthorize("hasRole('LEARNER')")
	public ResponseEntity<SessionResponse> create(@Valid @RequestBody SessionRequest request) {
		return ResponseEntity.ok(service.create(request));
	}

	@Operation(summary = "Get my sessions", description = "Returns sessions where the authenticated email is either the learner or assigned mentor.")
	@GetMapping("/me")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<Page<SessionResponse>> getMySessions(Pageable pageable) {
		return ResponseEntity.ok(service.getMySessions(pageable));
	}

	@Operation(summary = "Update session status", description = "Only the assigned mentor can accept, reject or complete the session.")
	@PutMapping("/{id}/status")
	@PreAuthorize("hasRole('MENTOR')")
	public ResponseEntity<SessionResponse> updateStatus(@PathVariable Long id,
			@Valid @RequestBody SessionStatusUpdateRequest request) {
		return ResponseEntity.ok(service.updateStatus(id, request));
	}
}
