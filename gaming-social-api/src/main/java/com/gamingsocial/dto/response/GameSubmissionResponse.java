package com.gamingsocial.dto.response;
import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GameSubmissionResponse {
    private Long id;
    private UserSummaryResponse submittedBy;
    private String title;
    private String genre;
    private String platform;
    private String developer;
    private String publisher;
    private Integer releaseYear;
    private String coverImageUrl;
    private String description;
    private String status;
    private String reviewNote;
    private UserSummaryResponse reviewedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
