package com.gamingsocial.service;

import com.gamingsocial.dto.response.*;
import com.gamingsocial.model.enums.ListingStatus;
import com.gamingsocial.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchService {

    private final UserRepository userRepository;
    private final GameRepository gameRepository;
    private final PostRepository postRepository;
    private final MarketplaceListingRepository listingRepository;
    private final UserService userService;
    private final GameService gameService;
    private final PostService postService;
    private final MarketplaceService marketplaceService;

    public SearchResponse search(String query, int limit) {
        PageRequest pr = PageRequest.of(0, limit);

        var users = userRepository.searchUsers(query, pr).stream()
            .map(userService::toSummary).collect(Collectors.toList());

        var games = gameRepository.search(query, pr).stream()
            .map(gameService::toSummary).collect(Collectors.toList());

        var posts = postRepository.searchPosts(query, pr).stream()
            .map(p -> postService.toResponse(p, null)).collect(Collectors.toList());

        var listings = listingRepository.searchActive(query, pr).stream()
            .map(ml -> MarketplaceListingResponse.builder()
                .id(ml.getId()).seller(userService.toSummary(ml.getSeller()))
                .game(gameService.toSummary(ml.getUserGame().getGame()))
                .title(ml.getTitle()).description(ml.getDescription()).price(ml.getPrice())
                .condition(ml.getCondition().name()).status(ml.getStatus().name())
                .imageUrl(ml.getImageUrl()).createdAt(ml.getCreatedAt()).updatedAt(ml.getUpdatedAt()).build())
            .collect(Collectors.toList());

        return SearchResponse.builder()
            .users(users).games(games).posts(posts).listings(listings).build();
    }
}
