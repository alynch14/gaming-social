package com.gamingsocial.dto.response;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AdminStatsResponse {
    private long totalUsers;
    private long totalGames;
    private long totalPosts;
    private long totalReviews;
    private long pendingSubmissions;
    private long bannedUsers;
    private long adminUsers;
    private long totalMarketplaceListings;
}
