package com.gamingsocial.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GameSummaryResponse {
    private Long id;
    private String title;
    private String genre;
    private String platform;
    private String coverImageUrl;
}
