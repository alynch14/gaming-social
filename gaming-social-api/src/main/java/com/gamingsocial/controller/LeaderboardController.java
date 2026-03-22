package com.gamingsocial.controller;

import com.gamingsocial.dto.response.*;
import com.gamingsocial.service.LeaderboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboards")
@RequiredArgsConstructor
@Tag(name = "Leaderboards", description = "Player rankings and leaderboards")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping("/xp")
    @Operation(summary = "Get top players by XP (public)")
    public ResponseEntity<ApiResponse<List<LeaderboardEntryResponse>>> getTopByXp(
            @RequestParam(defaultValue = "50") int limit) {
        int safeLimit = Math.min(limit, 100);
        return ResponseEntity.ok(ApiResponse.success(leaderboardService.getTopByXp(safeLimit)));
    }
}
