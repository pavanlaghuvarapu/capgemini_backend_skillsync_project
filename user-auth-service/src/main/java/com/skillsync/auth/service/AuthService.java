package com.skillsync.auth.service;

import com.skillsync.auth.dto.UserDtos.Request.LoginRequest;
import com.skillsync.auth.dto.UserDtos.Request.RegisterRequest;
import com.skillsync.auth.dto.UserDtos.Response.LoginResponse;
import com.skillsync.auth.dto.UserDtos.Response.UserResponse;

import com.skillsync.auth.entity.Role;
import com.skillsync.auth.entity.User;
import com.skillsync.auth.exception.BadRequestException;
import com.skillsync.auth.repository.UserRepository;
import com.skillsync.auth.security.JwtUtil;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;
	private final ModelMapper modelMapper;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil,
			ModelMapper modelMapper) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtUtil = jwtUtil;
		this.modelMapper = modelMapper;
	}

	// register
	public UserResponse register(RegisterRequest request) {
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new BadRequestException("Email is already registered");
		}

		// Every new registration is always ROLE_LEARNER.
		// There is no way to register as ROLE_ADMIN through this API.
		User user = User.builder().name(request.getName()).email(request.getEmail())
				.password(passwordEncoder.encode(request.getPassword())).role(Role.ROLE_LEARNER).build();

		User saved = userRepository.save(user);
		return modelMapper.map(saved, UserResponse.class);
	}

	// login
	public LoginResponse login(LoginRequest request) {
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new BadRequestException("Invalid email or password"));

		if (!user.isEnabled() || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			throw new BadRequestException("Invalid email or password");
		}

		String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());

		return LoginResponse.builder().token(token).userId(user.getId()).email(user.getEmail())
				.role(user.getRole().name()).build();
	}
}
