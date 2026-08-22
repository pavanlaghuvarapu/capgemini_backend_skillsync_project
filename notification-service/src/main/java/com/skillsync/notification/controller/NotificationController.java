package com.skillsync.notification.controller;

import com.skillsync.notification.entity.Notification;
import com.skillsync.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notifications")
@Tag(name = "Notifications", description = "Notifications created from asynchronous SkillSync events")
@SecurityRequirement(name = "Bearer Authentication")
public class NotificationController {

	private final NotificationService service;

	public NotificationController(NotificationService service) {
		this.service = service;
	}

	@Operation(summary = "Get my notifications")
	@GetMapping("/me")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<Page<Notification>> getMyNotifications(Authentication authentication, Pageable pageable) {

		return ResponseEntity.ok(service.getMyNotifications(authentication.getName(), pageable));
	}
}