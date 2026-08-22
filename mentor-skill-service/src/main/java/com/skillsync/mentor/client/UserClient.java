package com.skillsync.mentor.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "user-auth-service", fallback = UserClientFallback.class, configuration = FeignAuthConfig.class)
public interface UserClient {
	@PutMapping("/internal/users/role")
	void updateUserRole(@RequestParam("email") String email, @RequestParam("role") String role);
}
