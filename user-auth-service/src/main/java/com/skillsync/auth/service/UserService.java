package com.skillsync.auth.service;

import com.skillsync.auth.dto.UserDtos.Request.UserRequest;
import com.skillsync.auth.dto.UserDtos.Response.UserResponse;
import com.skillsync.auth.entity.Role;
import com.skillsync.auth.entity.User;
import com.skillsync.auth.exception.BadRequestException;
import com.skillsync.auth.exception.ResourceNotFoundException;
import com.skillsync.auth.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
	private final UserRepository userRepository;
	private final ModelMapper modelMapper;

	public UserService(UserRepository userRepository, ModelMapper modelMapper) {
		this.userRepository = userRepository;
		this.modelMapper = modelMapper;
	}

	public UserResponse getMe() {
		return toResponse(findByEmail(currentEmail()));
	}

	// updating user details
	public UserResponse updateMe(UserRequest request) {
		User user = findByEmail(currentEmail());
		user.setName(request.getName());
		user.setBio(request.getBio());
		return toResponse(userRepository.save(user));
	}

	/**
	 * Internal service-to-service operation used only after admin mentor approval.
	 */
	// updating role
	public void updateRole(String email, String role) {
		User user = findByEmail(email);
		Role newRole;
		try {
			newRole = Role.valueOf(role);
		} catch (IllegalArgumentException ex) {
			throw new BadRequestException("Invalid role: " + role);
		}
		if (newRole != Role.ROLE_MENTOR) {
			throw new BadRequestException("This operation can only promote a user to MENTOR");
		}
		user.setRole(newRole);
		userRepository.save(user);
	}

	private User findByEmail(String email) {
		return userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	private UserResponse toResponse(User user) {
		return modelMapper.map(user, UserResponse.class);
	}

	private String currentEmail() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
			throw new AccessDeniedException("Authenticated user not found");
		}
		return authentication.getName();
	}
}
