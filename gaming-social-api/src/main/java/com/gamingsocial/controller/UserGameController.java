package com.gamingsocial.controller;

import com.gamingsocial.dto.request.UserGameRequest;
import com.gamingsocial.dto.response.*;
import com.gamingsocial.model.enums.BacklogStatus;
import com.gamingsocial.service.UserGameService;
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
@RequestMapping("/api/library")
@RequiredArgsConstructor
@Tag(name = "Game Library", description = "User game library and backlog management")
@SecurityRequirement(name = "bearerAuth")
public class UserGameController {

    private final UserGameService userGameService;

    @PostMapping
    @Operation(summary = "Add a game to library")
    public ResponseEntity<ApiResponse<UserGameResponse>> addGame(@Valid @RequestBody UserGameRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Game added to library", userGameService.addGame(request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a game entry")
    public ResponseEntity<ApiResponse<UserGameResponse>> updateGame(
            @PathVariable Long id, @Valid @RequestBody UserGameRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Entry updated", userGameService.updateGame(id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove a game from library")
    public ResponseEntity<ApiResponse<Void>> removeGame(@PathVariable Long id) {
        userGameService.removeGame(id);
        return ResponseEntity.ok(ApiResponse.success("Game removed from library", null));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get a user's game library")
    public ResponseEntity<ApiResponse<PagedResponse<UserGameResponse>>> getLibrary(
            @PathVariable Long userId,
            @RequestParam(required = false) BacklogStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(userGameService.getLibrary(userId, status, pageable)));
    }

    @GetMapping("/user/{userId}/stats")
    @Operation(summary = "Get a user's game stats")
    public ResponseEntity<ApiResponse<GameStatsResponse>> getStats(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(userGameService.getStats(userId)));
    }
}
