package com.skillsync.auth.controller;

import com.skillsync.auth.dto.UserDtos.Request.UserRequest;
import com.skillsync.auth.dto.UserDtos.Response.UserResponse;
import com.skillsync.auth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@Tag(name = "Users", description = "Authenticated user profile management")
public class UserController {
	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	//api for checking the datils of authenticated user
	@Operation(summary = "Get my profile", description = "Returns the profile of the authenticated user. The identity comes from the JWT email claim.")
	@GetMapping("/me")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<UserResponse> getMe() {
		return ResponseEntity.ok(userService.getMe());
	}

	//updating user details api
	@Operation(summary = "Update my profile", description = "Updates the authenticated user's profile without accepting a user ID from the client.")
	@PutMapping("/me")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<UserResponse> updateMe(@Valid @RequestBody UserRequest request) {
		return ResponseEntity.ok(userService.updateMe(request));
	}
}
