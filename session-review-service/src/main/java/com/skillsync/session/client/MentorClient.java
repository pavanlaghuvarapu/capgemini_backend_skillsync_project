package com.skillsync.session.client;

import com.skillsync.session.dto.SessionDtos.Response.MentorResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "mentor-skill-service", configuration = FeignAuthConfig.class)
public interface MentorClient {
	@GetMapping("/internal/mentors/approved")
	MentorResponse getApprovedMentor(@RequestParam("email") String email);

	@PutMapping("/internal/mentors/rating")
	void addRating(@RequestParam("email") String email, @RequestParam("rating") Double rating);
}
