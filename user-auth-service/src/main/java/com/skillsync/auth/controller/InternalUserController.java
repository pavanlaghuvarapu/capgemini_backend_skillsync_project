package com.skillsync.auth.controller;

import com.skillsync.auth.service.UserService;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@Hidden
@RequestMapping("/internal/users")
public class InternalUserController {
	private final UserService userService;

	public InternalUserController(UserService userService) {
		this.userService = userService;
	}

	@PutMapping("/role")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> updateRole(
	        @RequestParam String email,
	        @RequestParam String role) {

	    userService.updateRole(email, role);

	    return ResponseEntity.noContent().build();
	}
}
