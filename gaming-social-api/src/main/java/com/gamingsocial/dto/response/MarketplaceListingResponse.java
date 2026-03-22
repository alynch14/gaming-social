package com.gamingsocial.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MarketplaceListingResponse {
    private Long id;
    private UserSummaryResponse seller;
    private GameSummaryResponse game;
    private String title;
    private String description;
    private BigDecimal price;
    private String condition;
    private String status;
    private String imageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
