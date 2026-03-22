package com.gamingsocial.dto.request;
import com.gamingsocial.model.enums.ListingCondition;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class MarketplaceListingRequest {
    @NotNull
    private Long userGameId;

    @NotBlank @Size(max = 200)
    private String title;

    @Size(max = 2000)
    private String description;

    @NotNull @DecimalMin("0.01") @DecimalMax("9999.99")
    private BigDecimal price;

    private ListingCondition condition = ListingCondition.GOOD;
    private String imageUrl;
}
