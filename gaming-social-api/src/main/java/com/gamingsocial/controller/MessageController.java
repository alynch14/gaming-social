package com.gamingsocial.controller;

import com.gamingsocial.dto.request.MessageRequest;
import com.gamingsocial.dto.response.*;
import com.gamingsocial.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Tag(name = "Messages", description = "Direct messaging between users")
@SecurityRequirement(name = "bearerAuth")
public class MessageController {

    private final MessageService messageService;

    @PostMapping("/send/{receiverId}")
    @Operation(summary = "Send a direct message")
    public ResponseEntity<ApiResponse<MessageResponse>> sendMessage(
            @PathVariable Long receiverId,
            @Valid @RequestBody MessageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Message sent", messageService.sendMessage(receiverId, request)));
    }

    @GetMapping("/conversation/{userId}")
    @Operation(summary = "Get conversation with a user (marks as read)")
    public ResponseEntity<ApiResponse<List<MessageResponse>>> getConversation(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(messageService.getAndMarkConversation(userId)));
    }

    @GetMapping("/conversations")
    @Operation(summary = "Get list of conversation partners")
    public ResponseEntity<ApiResponse<List<UserSummaryResponse>>> getConversations() {
        return ResponseEntity.ok(ApiResponse.success(messageService.getConversationPartners()));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Get count of unread messages")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {
        return ResponseEntity.ok(ApiResponse.success(messageService.getUnreadCount()));
    }
}
