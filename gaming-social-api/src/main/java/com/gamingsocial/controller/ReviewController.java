package com.gamingsocial.controller;

import com.gamingsocial.dto.request.ReviewRequest;
import com.gamingsocial.dto.response.*;
import com.gamingsocial.service.ReviewService;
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
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Game reviews and ratings")
@SecurityRequirement(name = "bearerAuth")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/games/{gameId}/reviews")
    @Operation(summary = "Write a review for a game")
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @PathVariable Long gameId,
            @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Review submitted", reviewService.createReview(gameId, request)));
    }

    @GetMapping("/games/{gameId}/reviews")
    @Operation(summary = "Get all reviews for a game")
    public ResponseEntity<ApiResponse<PagedResponse<ReviewResponse>>> getGameReviews(
            @PathVariable Long gameId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getGameReviews(gameId, pageable)));
    }

    @GetMapping("/users/{userId}/reviews")
    @Operation(summary = "Get all reviews by a user")
    public ResponseEntity<ApiResponse<PagedResponse<ReviewResponse>>> getUserReviews(
            @PathVariable Long userId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getUserReviews(userId, pageable)));
    }

    @PutMapping("/reviews/{reviewId}")
    @Operation(summary = "Update a review")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Review updated", reviewService.updateReview(reviewId, request)));
    }

    @DeleteMapping("/reviews/{reviewId}")
    @Operation(summary = "Delete a review")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok(ApiResponse.success("Review deleted", null));
    }

    @PostMapping("/reviews/{reviewId}/helpful")
    @Operation(summary = "Vote a review as helpful")
    public ResponseEntity<ApiResponse<ReviewResponse>> voteHelpful(@PathVariable Long reviewId) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.voteHelpful(reviewId)));
    }

    @DeleteMapping("/reviews/{reviewId}/helpful")
    @Operation(summary = "Remove helpful vote from a review")
    public ResponseEntity<ApiResponse<ReviewResponse>> removeHelpfulVote(@PathVariable Long reviewId) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.removeHelpfulVote(reviewId)));
    }
}
