package com.gamingsocial.controller;

import com.gamingsocial.dto.response.*;
import com.gamingsocial.service.FriendshipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/friendships")
@RequiredArgsConstructor
@Tag(name = "Friendships", description = "Friend request management")
@SecurityRequirement(name = "bearerAuth")
public class FriendshipController {

    private final FriendshipService friendshipService;

    @PostMapping("/request/{addresseeId}")
    @Operation(summary = "Send a friend request")
    public ResponseEntity<ApiResponse<FriendshipResponse>> sendRequest(@PathVariable Long addresseeId) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Friend request sent", friendshipService.sendFriendRequest(addresseeId)));
    }

    @PutMapping("/{friendshipId}/accept")
    @Operation(summary = "Accept a friend request")
    public ResponseEntity<ApiResponse<FriendshipResponse>> acceptRequest(@PathVariable Long friendshipId) {
        return ResponseEntity.ok(ApiResponse.success("Friend request accepted", friendshipService.acceptFriendRequest(friendshipId)));
    }

    @DeleteMapping("/{friendshipId}/decline")
    @Operation(summary = "Decline or cancel a friend request")
    public ResponseEntity<ApiResponse<Void>> declineRequest(@PathVariable Long friendshipId) {
        friendshipService.declineFriendRequest(friendshipId);
        return ResponseEntity.ok(ApiResponse.success("Friend request declined", null));
    }

    @PostMapping("/block/{userId}")
    @Operation(summary = "Block a user")
    public ResponseEntity<ApiResponse<Void>> blockUser(@PathVariable Long userId) {
        friendshipService.blockUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User blocked", null));
    }

    @DeleteMapping("/remove/{friendId}")
    @Operation(summary = "Remove a friend")
    public ResponseEntity<ApiResponse<Void>> removeFriend(@PathVariable Long friendId) {
        friendshipService.removeFriend(friendId);
        return ResponseEntity.ok(ApiResponse.success("Friend removed", null));
    }

    @GetMapping("/pending")
    @Operation(summary = "Get pending friend requests")
    public ResponseEntity<ApiResponse<List<FriendshipResponse>>> getPending() {
        return ResponseEntity.ok(ApiResponse.success(friendshipService.getPendingRequests()));
    }

    @GetMapping
    @Operation(summary = "Get all friends")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getFriends() {
        return ResponseEntity.ok(ApiResponse.success(friendshipService.getFriends()));
    }
}
