package com.skillsync.group.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public final class GroupDtos {
    private GroupDtos() {}

    public static class Request {

        @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
        public static class GroupRequest {
            @NotBlank(message = "Group name is required")
            private String name;

            @NotBlank(message = "Topic is required")
            private String topic;

            @Size(max = 1000)
            private String description;

            @Min(value = 2, message = "A group must allow at least 2 members")
            @Max(value = 100, message = "A group cannot exceed 100 members")
            private Integer maxMembers = 50;
        }

    }

    public static class Response {

        @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
        public static class GroupResponse {
            private Long id;
            private String name;
            private String topic;
            private String description;
            private String createdByEmail;
            private Integer maxMembers;
            private List<String> memberEmails;
            private LocalDateTime createdAt;
            private LocalDateTime updatedAt;
        }

    }
}
