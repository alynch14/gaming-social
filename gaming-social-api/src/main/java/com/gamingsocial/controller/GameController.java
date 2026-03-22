package com.gamingsocial.controller;

import com.gamingsocial.dto.request.GameRequest;
import com.gamingsocial.dto.response.*;
import com.gamingsocial.service.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
@Tag(name = "Games", description = "Game catalog management")
public class GameController {

    private final GameService gameService;

    @GetMapping
    @Operation(summary = "Get all games")
    public ResponseEntity<ApiResponse<PagedResponse<GameResponse>>> getAllGames(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(gameService.getAllGames(pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get game by ID")
    public ResponseEntity<ApiResponse<GameResponse>> getGame(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(gameService.getGame(id)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search games")
    public ResponseEntity<ApiResponse<PagedResponse<GameResponse>>> searchGames(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(gameService.searchGames(q, pageable)));
    }

    @GetMapping("/genre/{genre}")
    @Operation(summary = "Get games by genre")
    public ResponseEntity<ApiResponse<PagedResponse<GameResponse>>> getByGenre(
            @PathVariable String genre,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(gameService.getByGenre(genre, pageable)));
    }

    @GetMapping("/platform/{platform}")
    @Operation(summary = "Get games by platform")
    public ResponseEntity<ApiResponse<PagedResponse<GameResponse>>> getByPlatform(
            @PathVariable String platform,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(gameService.getByPlatform(platform, pageable)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a game (Admin only)")
    public ResponseEntity<ApiResponse<GameResponse>> createGame(@Valid @RequestBody GameRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Game created", gameService.createGame(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update a game (Admin only)")
    public ResponseEntity<ApiResponse<GameResponse>> updateGame(
            @PathVariable Long id, @Valid @RequestBody GameRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Game updated", gameService.updateGame(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete a game (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteGame(@PathVariable Long id) {
        gameService.deleteGame(id);
        return ResponseEntity.ok(ApiResponse.success("Game deleted", null));
    }
}
