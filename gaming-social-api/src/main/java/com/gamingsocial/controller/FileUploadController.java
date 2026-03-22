package com.gamingsocial.controller;

import com.gamingsocial.dto.response.ApiResponse;
import com.gamingsocial.service.FileStorageService;
import com.gamingsocial.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
@Tag(name = "File Upload", description = "Upload avatars and screenshots")
@SecurityRequirement(name = "bearerAuth")
public class FileUploadController {

    private final FileStorageService fileStorageService;
    private final UserService userService;

    @PostMapping("/avatar")
    @Operation(summary = "Upload a profile avatar")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadAvatar(
            @RequestParam("file") MultipartFile file) {
        String url = fileStorageService.storeFile(file, "avatars");
        return ResponseEntity.ok(ApiResponse.success("Avatar uploaded", Map.of("url", url)));
    }

    @PostMapping("/screenshot")
    @Operation(summary = "Upload a game screenshot for a post")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadScreenshot(
            @RequestParam("file") MultipartFile file) {
        String url = fileStorageService.storeFile(file, "screenshots");
        return ResponseEntity.ok(ApiResponse.success("Screenshot uploaded", Map.of("url", url)));
    }

    @PostMapping("/listing-image")
    @Operation(summary = "Upload an image for a marketplace listing")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadListingImage(
            @RequestParam("file") MultipartFile file) {
        String url = fileStorageService.storeFile(file, "listings");
        return ResponseEntity.ok(ApiResponse.success("Image uploaded", Map.of("url", url)));
    }
}
