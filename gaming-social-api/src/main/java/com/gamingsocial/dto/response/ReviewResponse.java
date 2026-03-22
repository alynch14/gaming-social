package com.gamingsocial.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ReviewResponse {
    private Long id;
    private UserSummaryResponse user;
    private GameSummaryResponse game;
    private Integer rating;
    private String content;
    private int helpfulVotes;
    private boolean hasVotedHelpful;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
