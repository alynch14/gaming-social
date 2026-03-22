package com.gamingsocial.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class LeaderboardEntryResponse {
    private int rank;
    private UserSummaryResponse user;
    private Long xp;
    private Integer level;
    private long achievementCount;
    private long gamesCompleted;
}
