package com.skillsync.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

public final class UserDtos {
	private UserDtos() {
	}

	public static class Request {
		@Getter
		@Setter
		@Builder
		@NoArgsConstructor
		@AllArgsConstructor
		public static class LoginRequest {
			@NotBlank(message = "Email is required")
			@Email(message = "Email must be valid")
			private String email;
			@NotBlank(message = "Password is required")
			private String password;
		}

		@Getter
		@Setter
		@Builder
		@NoArgsConstructor
		@AllArgsConstructor
		public static class RegisterRequest {
			@NotBlank(message = "Name is required")
			private String name;
			@NotBlank(message = "Email is required")
			@Email(message = "Email must be valid")
			private String email;
			@NotBlank(message = "Password is required")
			@Size(min = 6, message = "Password must be at least 6 characters")
			private String password;
		}

		@Getter
		@Setter
		@Builder
		@NoArgsConstructor
		@AllArgsConstructor
		public static class UserRequest {
			@NotBlank(message = "Name is required")
			private String name;
			private String bio;
		}
	}

	public static class Response {
		@Getter
		@Setter
		@Builder
		@NoArgsConstructor
		@AllArgsConstructor
		public static class LoginResponse {
			private String token;
			private Long userId;
			private String email;
			private String role;
		}

		@Getter
		@Setter
		@Builder
		@NoArgsConstructor
		@AllArgsConstructor
		public static class UserResponse {
			private Long id;
			private String name;
			private String email;
			private String role;
			private String bio;
		}
	}
}
