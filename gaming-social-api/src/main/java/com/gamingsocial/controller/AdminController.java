package com.gamingsocial.controller;

import com.gamingsocial.dto.request.*;
import com.gamingsocial.dto.response.*;
import com.gamingsocial.service.AdminService;
import com.gamingsocial.service.GameSubmissionService;
import com.gamingsocial.service.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Administrative endpoints — requires ADMIN role")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final AdminService adminService;
    private final GameSubmissionService submissionService;
    private final GameService gameService;

    // ── Dashboard stats ───────────────────────────────────────────
    @GetMapping("/stats")
    @Operation(summary = "Get platform-wide stats for the admin dashboard")
    public ResponseEntity<ApiResponse<AdminStatsResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getStats()));
    }

    // ── User management ───────────────────────────────────────────
    @GetMapping("/users")
    @Operation(summary = "List all users (paginated)")
    public ResponseEntity<ApiResponse<PagedResponse<UserResponse>>> getAllUsers(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllUsers(pageable)));
    }

    @GetMapping("/users/{userId}")
    @Operation(summary = "Get a single user by ID")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getUserById(userId)));
    }

    @GetMapping("/users/search")
    @Operation(summary = "Search users by username or gamer tag")
    public ResponseEntity<ApiResponse<PagedResponse<UserResponse>>> searchUsers(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(adminService.searchUsers(q, pageable)));
    }

    @PutMapping("/users/{userId}/role")
    @Operation(summary = "Change a user's role")
    public ResponseEntity<ApiResponse<UserResponse>> updateRole(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRoleRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Role updated", adminService.updateRole(userId, request)));
    }

    @PutMapping("/users/{userId}/ban")
    @Operation(summary = "Ban a user")
    public ResponseEntity<ApiResponse<UserResponse>> banUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success("User banned", adminService.banUser(userId)));
    }

    @PutMapping("/users/{userId}/unban")
    @Operation(summary = "Unban a user")
    public ResponseEntity<ApiResponse<UserResponse>> unbanUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success("User unbanned", adminService.unbanUser(userId)));
    }

    @DeleteMapping("/users/{userId}")
    @Operation(summary = "Permanently delete a user account")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long userId) {
        adminService.deleteUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User deleted", null));
    }

    // ── Game submissions ──────────────────────────────────────────
    @GetMapping("/game-submissions")
    @Operation(summary = "List all pending game submissions")
    public ResponseEntity<ApiResponse<PagedResponse<GameSubmissionResponse>>> getPendingSubmissions(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(submissionService.getPendingSubmissions(pageable)));
    }

    @GetMapping("/game-submissions/all")
    @Operation(summary = "List all game submissions regardless of status")
    public ResponseEntity<ApiResponse<PagedResponse<GameSubmissionResponse>>> getAllSubmissions(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(submissionService.getAllSubmissions(pageable)));
    }

    @PutMapping("/game-submissions/{id}/approve")
    @Operation(summary = "Approve a submission — creates the game in the catalog")
    public ResponseEntity<ApiResponse<GameSubmissionResponse>> approveSubmission(
            @PathVariable Long id,
            @RequestBody(required = false) SubmissionReviewRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Submission approved", submissionService.approve(id, request)));
    }

    @PutMapping("/game-submissions/{id}/reject")
    @Operation(summary = "Reject a submission")
    public ResponseEntity<ApiResponse<GameSubmissionResponse>> rejectSubmission(
            @PathVariable Long id,
            @RequestBody(required = false) SubmissionReviewRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Submission rejected", submissionService.reject(id, request)));
    }

    // ── Game catalog management (admin-only updates) ──────────────
    @PutMapping("/games/{id}")
    @Operation(summary = "Update an existing game's details")
    public ResponseEntity<ApiResponse<GameResponse>> updateGame(
            @PathVariable Long id,
            @Valid @RequestBody GameRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Game updated", gameService.updateGame(id, request)));
    }

    @DeleteMapping("/games/{id}")
    @Operation(summary = "Remove a game from the catalog")
    public ResponseEntity<ApiResponse<Void>> deleteGame(@PathVariable Long id) {
        gameService.deleteGame(id);
        return ResponseEntity.ok(ApiResponse.success("Game deleted", null));
    }
}
