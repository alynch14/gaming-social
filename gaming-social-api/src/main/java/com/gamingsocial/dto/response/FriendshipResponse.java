package com.gamingsocial.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class FriendshipResponse {
    private Long id;
    private UserSummaryResponse requester;
    private UserSummaryResponse addressee;
    private String status;
    private LocalDateTime createdAt;
}
