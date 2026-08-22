package com.skillsync.mentor.client;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Configuration
public class FeignAuthConfig {

	@Bean
	public RequestInterceptor authHeaderInterceptor() {

		return template -> {

			Authentication auth = SecurityContextHolder.getContext().getAuthentication();

			if (auth != null && auth.isAuthenticated()) {

				String email = auth.getName();

				String userId = String.valueOf(auth.getCredentials());

				String role = auth.getAuthorities().stream().findFirst().map(a -> a.getAuthority()).orElse(null);

				template.header("X-Auth-User-Email", email);

				template.header("X-Auth-User-Id", userId);

				template.header("X-Auth-User-Role", role);
			}
		};
	}
}