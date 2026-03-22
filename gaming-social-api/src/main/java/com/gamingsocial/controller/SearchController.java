package com.gamingsocial.controller;

import com.gamingsocial.dto.response.*;
import com.gamingsocial.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Global search across users, games, posts, and listings")
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    @Operation(summary = "Search across all entities (public)")
    public ResponseEntity<ApiResponse<SearchResponse>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(ApiResponse.success(searchService.search(q, Math.min(limit, 20))));
    }
}
