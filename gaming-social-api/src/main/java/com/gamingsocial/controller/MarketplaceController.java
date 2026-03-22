package com.gamingsocial.controller;

import com.gamingsocial.dto.request.MarketplaceListingRequest;
import com.gamingsocial.dto.request.PurchaseRequest;
import com.gamingsocial.dto.response.*;
import com.gamingsocial.service.MarketplaceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/marketplace")
@RequiredArgsConstructor
@Tag(name = "Marketplace", description = "Buy and sell games from user libraries")
@SecurityRequirement(name = "bearerAuth")
public class MarketplaceController {

    private final MarketplaceService marketplaceService;

    @PostMapping("/listings")
    @Operation(summary = "Create a new listing")
    public ResponseEntity<ApiResponse<MarketplaceListingResponse>> createListing(
            @Valid @RequestBody MarketplaceListingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Listing created", marketplaceService.createListing(request)));
    }

    @GetMapping("/listings")
    @Operation(summary = "Browse active listings")
    public ResponseEntity<ApiResponse<PagedResponse<MarketplaceListingResponse>>> getListings(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(marketplaceService.getActiveListings(pageable)));
    }

    @GetMapping("/listings/search")
    @Operation(summary = "Search active listings")
    public ResponseEntity<ApiResponse<PagedResponse<MarketplaceListingResponse>>> searchListings(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(marketplaceService.searchListings(q, pageable)));
    }

    @GetMapping("/listings/game")
    @Operation(summary = "Search listings by game title")
    public ResponseEntity<ApiResponse<PagedResponse<MarketplaceListingResponse>>> searchByGame(
            @RequestParam String title,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(marketplaceService.searchByGame(title, pageable)));
    }

    @GetMapping("/listings/{id}")
    @Operation(summary = "Get a specific listing")
    public ResponseEntity<ApiResponse<MarketplaceListingResponse>> getListing(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(marketplaceService.getListing(id)));
    }

    @GetMapping("/listings/mine")
    @Operation(summary = "Get my listings")
    public ResponseEntity<ApiResponse<PagedResponse<MarketplaceListingResponse>>> getMyListings(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(marketplaceService.getMyListings(pageable)));
    }

    @DeleteMapping("/listings/{id}")
    @Operation(summary = "Cancel a listing")
    public ResponseEntity<ApiResponse<Void>> cancelListing(@PathVariable Long id) {
        marketplaceService.cancelListing(id);
        return ResponseEntity.ok(ApiResponse.success("Listing cancelled", null));
    }

    @PostMapping("/listings/{id}/purchase")
    @Operation(summary = "Purchase a listing")
    public ResponseEntity<ApiResponse<MarketplaceTransactionResponse>> purchase(
            @PathVariable Long id,
            @Valid @RequestBody PurchaseRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Purchase successful", marketplaceService.purchase(id, request)));
    }

    @GetMapping("/purchases")
    @Operation(summary = "Get my purchase history")
    public ResponseEntity<ApiResponse<PagedResponse<MarketplaceTransactionResponse>>> getPurchases(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(marketplaceService.getPurchases(pageable)));
    }

    @GetMapping("/sales")
    @Operation(summary = "Get my sales history")
    public ResponseEntity<ApiResponse<PagedResponse<MarketplaceTransactionResponse>>> getSales(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(marketplaceService.getSales(pageable)));
    }
}
