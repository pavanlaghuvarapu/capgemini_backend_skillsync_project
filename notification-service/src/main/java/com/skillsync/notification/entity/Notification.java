package com.skillsync.notification.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications", uniqueConstraints = {
        @UniqueConstraint(name = "uk_notification_event_recipient", columnNames = {"sourceEventId", "recipientEmail"})
}, indexes = {
        @Index(name = "idx_notification_recipient", columnList = "recipientEmail"),
        @Index(name = "idx_notification_created_at", columnList = "createdAt")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private UUID notificationKey;

    @Column(nullable = false)
    private UUID sourceEventId;

    @Column(nullable = false)
    private Long sessionId;

    @Column(nullable = false)
    private String recipientEmail;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}
