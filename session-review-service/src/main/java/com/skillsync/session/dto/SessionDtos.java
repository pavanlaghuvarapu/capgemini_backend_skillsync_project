package com.skillsync.session.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

public final class SessionDtos {
	private SessionDtos() {
	}

	public static class Request {
		@Getter
		@Setter
		@Builder
		@NoArgsConstructor
		@AllArgsConstructor
		public static class SessionRequest {
			@NotBlank
			private String mentorEmail;
			@NotBlank
			private String topic;
			private String description;
			@NotNull
			@Future
			private LocalDateTime scheduledAt;
			@Min(30)
			@Max(180)
			private Integer durationMinutes = 60;
		}

		@Getter
		@Setter
		@Builder
		@NoArgsConstructor
		@AllArgsConstructor
		public static class SessionStatusUpdateRequest {
			@NotBlank
			private String status;
			private String rejectionReason;
		}

		@Getter
		@Setter
		@Builder
		@NoArgsConstructor
		@AllArgsConstructor
		public static class ReviewRequest {
			@NotNull
			private Long sessionId;
			@NotNull
			@Min(1)
			@Max(5)
			private Integer rating;
			@Size(max = 1000)
			private String comment;
		}
	}

	public static class Response {
		@Getter
		@Setter
		@Builder
		@NoArgsConstructor
		@AllArgsConstructor
		public static class MentorResponse {
			private String email;
			private String status;
			private Double averageRating;
			private Integer totalReviews;
		}

		@Getter
		@Setter
		@Builder
		@NoArgsConstructor
		@AllArgsConstructor
		public static class SessionResponse {
			private Long id;
			private String learnerEmail;
			private String mentorEmail;
			private String topic;
			private String description;
			private LocalDateTime scheduledAt;
			private Integer durationMinutes;
			private String status;
			private String rejectionReason;
			private LocalDateTime createdAt;
			private LocalDateTime updatedAt;
		}

		@Getter
		@Setter
		@Builder
		@NoArgsConstructor
		@AllArgsConstructor
		public static class ReviewResponse {
			private Long id;
			private Long sessionId;
			private String reviewerEmail;
			private String mentorEmail;
			private Integer rating;
			private String comment;
			private LocalDateTime createdAt;
		}
	}
}
