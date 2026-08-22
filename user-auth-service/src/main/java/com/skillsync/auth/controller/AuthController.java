package com.skillsync.auth.controller;

import com.skillsync.auth.dto.UserDtos.Request.LoginRequest;
import com.skillsync.auth.dto.UserDtos.Request.RegisterRequest;
import com.skillsync.auth.dto.UserDtos.Response.LoginResponse;
import com.skillsync.auth.dto.UserDtos.Response.UserResponse;

import com.skillsync.auth.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "Registration and login")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	//register api
	@Operation(summary = "Register a new learner", description = "Creates a new SkillSync account. Every newly registered user is assigned the LEARNER role by default.", security = {})
	@PostMapping("/register")
	public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
		return ResponseEntity.ok(authService.register(request));
	}

	//login api
	@Operation(summary = "Login user", description = "Authenticates the user and returns a JWT token. Use the token in the Authorize button for protected APIs.", security = {})
	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
		return ResponseEntity.ok(authService.login(request));
	}
}
