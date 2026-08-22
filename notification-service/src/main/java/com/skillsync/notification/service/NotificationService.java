package com.skillsync.notification.service;

import com.skillsync.notification.entity.Notification;
import com.skillsync.notification.entity.NotificationStatus;
import com.skillsync.notification.messaging.SessionCreatedEvent;
import com.skillsync.notification.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class NotificationService {

	private final NotificationRepository repository;

	public NotificationService(NotificationRepository repository) {
		this.repository = repository;
	}

	@Transactional
	public void handleSessionCreated(SessionCreatedEvent event) {
		if (event.getEventId() == null) {
			throw new IllegalArgumentException("SessionCreatedEvent eventId is required");
		}

		if (repository.existsBySourceEventId(event.getEventId())) {
			return;
		}

		String when = event.getScheduledAt() == null ? "the scheduled time"
				: event.getScheduledAt().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));

		saveNotification(event, event.getLearnerEmail(), "Mentoring session booked", "Your mentoring session for '"
				+ event.getTopic() + "' with " + event.getMentorEmail() + " is booked for " + when + ".");

		saveNotification(event, event.getMentorEmail(), "New mentoring session request",
				"You have a mentoring session request from " + event.getLearnerEmail() + " for '" + event.getTopic()
						+ "' at " + when + ".");
	}

	private void saveNotification(SessionCreatedEvent event, String recipient, String title, String message) {
		if (recipient == null || recipient.isBlank()) {
			return;
		}

		repository.save(Notification.builder().notificationKey(UUID.randomUUID()).sourceEventId(event.getEventId())
				.sessionId(event.getSessionId()).recipientEmail(recipient).title(title).message(message)
				.status(NotificationStatus.UNREAD).createdAt(java.time.LocalDateTime.now()).build());
	}

	public Page<Notification> getMyNotifications(String email, Pageable pageable) {
		return repository.findByRecipientEmailOrderByCreatedAtDesc(email, pageable);
	}
}
