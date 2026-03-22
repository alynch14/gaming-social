package com.gamingsocial.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SearchResponse {
    private List<UserSummaryResponse> users;
    private List<GameSummaryResponse> games;
    private List<PostResponse> posts;
    private List<MarketplaceListingResponse> listings;
}
