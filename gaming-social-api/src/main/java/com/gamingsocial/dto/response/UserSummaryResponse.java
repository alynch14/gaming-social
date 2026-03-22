package com.gamingsocial.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserSummaryResponse {
    private Long id;
    private String username;
    private String avatarUrl;
    private String gamerTag;
    private Integer level;
}
