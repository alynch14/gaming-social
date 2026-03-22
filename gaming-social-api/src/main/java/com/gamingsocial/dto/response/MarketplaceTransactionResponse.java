package com.gamingsocial.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MarketplaceTransactionResponse {
    private Long id;
    private MarketplaceListingResponse listing;
    private UserSummaryResponse buyer;
    private UserSummaryResponse seller;
    private BigDecimal finalPrice;
    private String transactionStatus;
    private String buyerMessage;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
