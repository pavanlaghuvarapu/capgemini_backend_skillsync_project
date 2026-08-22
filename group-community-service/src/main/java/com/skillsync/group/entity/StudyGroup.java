package com.skillsync.group.entity;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDateTime; import java.util.*;
@Entity @Table(name="study_groups") @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class StudyGroup { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(nullable=false) private String name; @Column(length=1000) private String description; @Column(nullable=false) private String topic; @Column(name="created_by_email",nullable=false) private String createdByEmail; @Builder.Default @Column(nullable=false) private Integer maxMembers=50;
 @Builder.Default @ElementCollection(fetch=FetchType.EAGER) @CollectionTable(name="group_members",joinColumns=@JoinColumn(name="group_id")) @Column(name="member_email",nullable=false) private List<String> memberEmails=new ArrayList<>();
 @Column(nullable=false,updatable=false) private LocalDateTime createdAt; private LocalDateTime updatedAt; @PrePersist void prePersist(){createdAt=LocalDateTime.now();updatedAt=createdAt;} @PreUpdate void preUpdate(){updatedAt=LocalDateTime.now();}
}
