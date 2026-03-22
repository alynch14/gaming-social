package com.gamingsocial.controller;

import com.gamingsocial.dto.response.*;
import com.gamingsocial.service.AchievementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/achievements")
@RequiredArgsConstructor
@Tag(name = "Achievements", description = "Achievement system and badges")
@SecurityRequirement(name = "bearerAuth")
public class AchievementController {

    private final AchievementService achievementService;

    @GetMapping
    @Operation(summary = "Get all available achievements")
    public ResponseEntity<ApiResponse<List<AchievementResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(achievementService.getAllAchievements()));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get achievements unlocked by a user")
    public ResponseEntity<ApiResponse<List<AchievementResponse>>> getUserAchievements(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(achievementService.getUserAchievements(userId)));
    }

    @PostMapping("/award/{userId}/{achievementId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Manually award an achievement (Admin only)")
    public ResponseEntity<ApiResponse<AchievementResponse>> awardAchievement(
            @PathVariable Long userId, @PathVariable Long achievementId) {
        return ResponseEntity.ok(ApiResponse.success("Achievement awarded", achievementService.awardAchievement(userId, achievementId)));
    }
}
