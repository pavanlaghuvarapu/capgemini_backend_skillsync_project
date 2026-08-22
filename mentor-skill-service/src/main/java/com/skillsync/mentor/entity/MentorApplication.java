package com.skillsync.mentor.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="mentor_applications")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class MentorApplication {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(name="user_email", nullable=false)
    private String userEmail;

    @ManyToMany(fetch=FetchType.EAGER)
    @JoinTable(name="mentor_application_skills",
            joinColumns=@JoinColumn(name="application_id"),
            inverseJoinColumns=@JoinColumn(name="skill_id"))
    @Builder.Default private List<Skill> skills=new ArrayList<>();

    @Column(length=1000) private String experience;
    @Column(length=100) private String availability;
    @Builder.Default @Column(nullable=false) private Double averageRating=0.0;
    @Builder.Default @Column(nullable=false) private Integer totalReviews=0;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private MentorApplicationStatus status;
    @Column(nullable=false, updatable=false) private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @PrePersist void prePersist(){ createdAt=LocalDateTime.now(); updatedAt=createdAt; }
    @PreUpdate void preUpdate(){ updatedAt=LocalDateTime.now(); }
}
