package com.gamingsocial.controller;

import com.gamingsocial.dto.request.CommentRequest;
import com.gamingsocial.dto.response.*;
import com.gamingsocial.service.CommentService;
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
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
@Tag(name = "Comments", description = "Post comments and reactions")
@SecurityRequirement(name = "bearerAuth")
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    @Operation(summary = "Add a comment to a post")
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(
            @PathVariable Long postId,
            @Valid @RequestBody CommentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Comment added", commentService.addComment(postId, request)));
    }

    @GetMapping
    @Operation(summary = "Get comments on a post")
    public ResponseEntity<ApiResponse<PagedResponse<CommentResponse>>> getComments(
            @PathVariable Long postId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(commentService.getComments(postId, pageable)));
    }

    @PutMapping("/{commentId}")
    @Operation(summary = "Update a comment")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @Valid @RequestBody CommentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Comment updated", commentService.updateComment(commentId, request)));
    }

    @DeleteMapping("/{commentId}")
    @Operation(summary = "Delete a comment")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable Long postId, @PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return ResponseEntity.ok(ApiResponse.success("Comment deleted", null));
    }

    @PostMapping("/{commentId}/like")
    @Operation(summary = "Like a comment")
    public ResponseEntity<ApiResponse<CommentResponse>> likeComment(
            @PathVariable Long postId, @PathVariable Long commentId) {
        return ResponseEntity.ok(ApiResponse.success(commentService.likeComment(commentId)));
    }

    @DeleteMapping("/{commentId}/like")
    @Operation(summary = "Unlike a comment")
    public ResponseEntity<ApiResponse<CommentResponse>> unlikeComment(
            @PathVariable Long postId, @PathVariable Long commentId) {
        return ResponseEntity.ok(ApiResponse.success(commentService.unlikeComment(commentId)));
    }
}
