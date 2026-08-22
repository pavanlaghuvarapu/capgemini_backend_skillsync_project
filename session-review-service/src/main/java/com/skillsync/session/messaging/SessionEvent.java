package com.skillsync.session.messaging;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionEvent {

    private UUID eventId;

    private Long sessionId;

    private String learnerEmail;

    private String mentorEmail;

    private String topic;

    private LocalDateTime scheduledAt;

    private String eventType;
}