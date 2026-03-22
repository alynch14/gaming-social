package com.gamingsocial.controller;

import com.gamingsocial.dto.request.GameSubmissionRequest;
import com.gamingsocial.dto.response.*;
import com.gamingsocial.service.GameSubmissionService;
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
@RequestMapping("/api/game-submissions")
@RequiredArgsConstructor
@Tag(name = "Game Submissions", description = "User-submitted game entries pending admin review")
@SecurityRequirement(name = "bearerAuth")
public class GameSubmissionController {

    private final GameSubmissionService submissionService;

    @PostMapping
    @Operation(summary = "Submit a new game for admin review")
    public ResponseEntity<ApiResponse<GameSubmissionResponse>> submit(
            @Valid @RequestBody GameSubmissionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Game submitted for review", submissionService.submit(request)));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my own submissions and their review status")
    public ResponseEntity<ApiResponse<PagedResponse<GameSubmissionResponse>>> getMySubmissions(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(submissionService.getMySubmissions(pageable)));
    }
}
