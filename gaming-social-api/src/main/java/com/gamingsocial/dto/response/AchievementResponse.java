package com.gamingsocial.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AchievementResponse {
    private Long id;
    private String name;
    private String description;
    private String iconUrl;
    private String badgeColor;
    private String category;
    private Integer xpReward;
    private Boolean isSecret;
    private boolean unlocked;
    private LocalDateTime unlockedAt;
}
