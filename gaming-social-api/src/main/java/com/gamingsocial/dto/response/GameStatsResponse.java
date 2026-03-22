package com.gamingsocial.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GameStatsResponse {
    private long totalGames;
    private long playing;
    private long completed;
    private long backlog;
    private long wishlist;
    private long dropped;
    private long onHold;
}
