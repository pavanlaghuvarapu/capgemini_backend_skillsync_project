package com.skillsync.session.entity;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDateTime;
@Entity @Table(name="sessions") @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Session { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="learner_email",nullable=false) private String learnerEmail;
 @Column(name="mentor_email",nullable=false) private String mentorEmail;
 @Column(nullable=false) private String topic; @Column(length=1000) private String description; @Column(nullable=false) private LocalDateTime scheduledAt;
 @Builder.Default @Column(nullable=false) private Integer durationMinutes=60;
 @Enumerated(EnumType.STRING) @Column(nullable=false) @Builder.Default private SessionStatus status=SessionStatus.PENDING;
 @Column(length=500) private String rejectionReason; @Column(nullable=false,updatable=false) private LocalDateTime createdAt; private LocalDateTime updatedAt;
 @PrePersist void prePersist(){createdAt=LocalDateTime.now();updatedAt=createdAt;} @PreUpdate void preUpdate(){updatedAt=LocalDateTime.now();}
}
