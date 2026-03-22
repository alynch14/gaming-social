package com.gamingsocial.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GameResponse {
    private Long id;
    private String title;
    private String genre;
    private String platform;
    private String coverImageUrl;
    private String description;
    private Integer releaseYear;
    private String developer;
    private String publisher;
    private Double averageRating;
    private long reviewCount;
    private LocalDateTime createdAt;
}
