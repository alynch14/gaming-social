package com.gamingsocial.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserGameResponse {
    private Long id;
    private GameSummaryResponse game;
    private String status;
    private Integer hoursPlayed;
    private Integer userRating;
    private String notes;
    private LocalDateTime addedAt;
    private LocalDateTime updatedAt;
}
