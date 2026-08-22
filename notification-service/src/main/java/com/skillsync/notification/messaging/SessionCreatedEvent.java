package com.skillsync.notification.messaging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionCreatedEvent {
    private UUID eventId;
    private Long sessionId;
    private String learnerEmail;
    private String mentorEmail;
    private String topic;
    private LocalDateTime scheduledAt;
}
