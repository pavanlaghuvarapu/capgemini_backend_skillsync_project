package com.skillsync.session.client;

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

				template.header("X-Auth-User-Email", auth.getName());

				template.header("X-Auth-User-Id", String.valueOf(auth.getCredentials()));

				template.header("X-Auth-User-Role", auth.getAuthorities().iterator().next().getAuthority());
			}
		};
	}
}
