package com.gamingsocial.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MessageResponse {
    private Long id;
    private UserSummaryResponse sender;
    private UserSummaryResponse receiver;
    private String content;
    private Boolean isRead;
    private LocalDateTime createdAt;
}
