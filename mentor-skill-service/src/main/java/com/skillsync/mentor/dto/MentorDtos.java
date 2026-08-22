package com.skillsync.mentor.dto;
import jakarta.validation.constraints.*; import lombok.*; import java.util.List;
public final class MentorDtos { private MentorDtos(){}
 public static class Request {
  @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor public static class MentorApplyRequest { @NotEmpty private List<Long> skillIds; private String experience; private String availability; }
  @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor public static class SkillRequest { @NotBlank private String name; private String category; }
 }
 public static class Response {
  @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor public static class SkillSummary { private Long id; private String name; private String category; }
  @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor public static class MentorResponse { private String email; private List<SkillSummary> skills; private String experience; private String availability; private Double averageRating; private Integer totalReviews; private String status; }
  @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor public static class MentorApplicationResponse { private Long applicationId; private String email; private List<SkillSummary> skills; private String experience; private String availability; private Double averageRating; private Integer totalReviews; private String status; }
  @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor public static class SkillResponse { private Long id; private String name; private String category; }
 }
}
