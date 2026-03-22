package com.gamingsocial.dto.response;
import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String bio;
    private String avatarUrl;
    private String gamerTag;
    private String role;
    private Integer level;
    private Long xp;
    private long followersCount;
    private long followingCount;
    private boolean isFollowing;
    private Boolean isBanned;
    private LocalDateTime createdAt;
}
