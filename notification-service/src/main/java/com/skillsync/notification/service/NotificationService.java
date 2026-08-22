package com.skillsync.notification.service;

import com.skillsync.notification.entity.Notification;
import com.skillsync.notification.entity.NotificationStatus;
import com.skillsync.notification.messaging.SessionEvent;
import com.skillsync.notification.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class NotificationService {

    private final NotificationRepository repository;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    
    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void handleSessionCreated(SessionEvent event) {

        validateEvent(event);

        if (repository.existsBySourceEventId(event.getEventId())) {
            return;
        }
        String when = getScheduledTime(event);
        saveNotification(
                event,
                event.getLearnerEmail(),
                "Mentoring session booked",
                "Your mentoring session for '" +
                        event.getTopic() +
                        "' with " +
                        event.getMentorEmail() +
                        " is booked for " +
                        when + "."
        );

        saveNotification(
                event,
                event.getMentorEmail(),
                "New mentoring session request",
                "You have a mentoring session request from " +
                        event.getLearnerEmail() +
                        " for '" +
                        event.getTopic() +
                        "' at " +
                        when + "."
        );
    }


    @Transactional
    public void handleSessionAccepted(SessionEvent event) {

        validateEvent(event);

        if (repository.existsBySourceEventId(event.getEventId())) {
            return;
        }

        String when = getScheduledTime(event);

        saveNotification(
                event,
                event.getLearnerEmail(),
                "Session Accepted",
                "Your mentoring session with " +
                        event.getMentorEmail() +
                        " for '" +
                        event.getTopic() +
                        "' has been accepted and is scheduled for " +
                        when + "."
        );

        saveNotification(
                event,
                event.getMentorEmail(),
                "Session Accepted",
                "You have accepted the mentoring session with " +
                        event.getLearnerEmail() +
                        " for '" +
                        event.getTopic() +
                        "' at " +
                        when + "."
        );
    }


    @Transactional
    public void handleSessionRejected(SessionEvent event) {

        validateEvent(event);

        if (repository.existsBySourceEventId(event.getEventId())) {
            return;
        }

        saveNotification(
                event,
                event.getLearnerEmail(),
                "Session Rejected",
                "Your mentoring session request with " +
                        event.getMentorEmail() +
                        " for '" +
                        event.getTopic() +
                        "' has been rejected."
        );
    }


    @Transactional
    public void handleSessionCompleted(SessionEvent event) {

        validateEvent(event);

        if (repository.existsBySourceEventId(event.getEventId())) {
            return;
        }

        saveNotification(
                event,
                event.getLearnerEmail(),
                "Session Completed",
                "Your mentoring session with " +
                        event.getMentorEmail() +
                        " for '" +
                        event.getTopic() +
                        "' has been completed."
        );

        saveNotification(
                event,
                event.getMentorEmail(),
                "Session Completed",
                "The mentoring session with " +
                        event.getLearnerEmail() +
                        " for '" +
                        event.getTopic() +
                        "' has been completed."
        );
    }


    @Transactional
    public void handleSessionCancelled(SessionEvent event) {

        validateEvent(event);

        if (repository.existsBySourceEventId(event.getEventId())) {
            return;
        }

        saveNotification(
                event,
                event.getLearnerEmail(),
                "Session Cancelled",
                "Your mentoring session with " +
                        event.getMentorEmail() +
                        " for '" +
                        event.getTopic() +
                        "' has been cancelled."
        );

        saveNotification(
                event,
                event.getMentorEmail(),
                "Session Cancelled",
                "The mentoring session with " +
                        event.getLearnerEmail() +
                        " for '" +
                        event.getTopic() +
                        "' has been cancelled."
        );
    }


    private void validateEvent(SessionEvent event) {

        if (event == null) {
            throw new IllegalArgumentException("SessionEvent is required");
        }

        if (event.getEventId() == null) {
            throw new IllegalArgumentException(
                    "SessionEvent eventId is required"
            );
        }
    }


    private String getScheduledTime(SessionEvent event) {

        return event.getScheduledAt() == null
                ? "the scheduled time"
                : event.getScheduledAt().format(FORMATTER);
    }


    private void saveNotification(
            SessionEvent event,
            String recipient,
            String title,
            String message) {

        if (recipient == null || recipient.isBlank()) {
            return;
        }

        repository.save(
                Notification.builder()
                        .notificationKey(UUID.randomUUID())
                        .sourceEventId(event.getEventId())
                        .sessionId(event.getSessionId())
                        .recipientEmail(recipient)
                        .title(title)
                        .message(message)
                        .status(NotificationStatus.UNREAD)
                        .createdAt(LocalDateTime.now())
                        .build()
        );
    }


    public Page<Notification> getMyNotifications(
            String email,
            Pageable pageable) {

        return repository.findByRecipientEmailOrderByCreatedAtDesc(
                email,
                pageable
        );
    }
}