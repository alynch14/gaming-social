package com.gamingsocial.service;

import com.gamingsocial.dto.request.GameRequest;
import com.gamingsocial.dto.response.GameResponse;
import com.gamingsocial.dto.response.GameSummaryResponse;
import com.gamingsocial.dto.response.PagedResponse;
import com.gamingsocial.exception.ResourceNotFoundException;
import com.gamingsocial.model.Game;
import com.gamingsocial.repository.GameRepository;
import com.gamingsocial.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GameService {

    private final GameRepository gameRepository;
    private final ReviewRepository reviewRepository;

    @Transactional
    public GameResponse createGame(GameRequest request) {
        Game game = Game.builder()
            .title(request.getTitle()).genre(request.getGenre()).platform(request.getPlatform())
            .coverImageUrl(request.getCoverImageUrl()).description(request.getDescription())
            .releaseYear(request.getReleaseYear()).developer(request.getDeveloper())
            .publisher(request.getPublisher()).build();
        return toResponse(gameRepository.save(game));
    }

    public GameResponse getGame(Long id) {
        return toResponse(findById(id));
    }

    public PagedResponse<GameResponse> getAllGames(Pageable pageable) {
        Page<Game> page = gameRepository.findAll(pageable);
        return PagedResponse.from(page.map(this::toResponse));
    }

    public PagedResponse<GameResponse> searchGames(String query, Pageable pageable) {
        Page<Game> page = gameRepository.search(query, pageable);
        return PagedResponse.from(page.map(this::toResponse));
    }

    public PagedResponse<GameResponse> getByGenre(String genre, Pageable pageable) {
        return PagedResponse.from(gameRepository.findByGenreIgnoreCase(genre, pageable).map(this::toResponse));
    }

    public PagedResponse<GameResponse> getByPlatform(String platform, Pageable pageable) {
        return PagedResponse.from(gameRepository.findByPlatformIgnoreCase(platform, pageable).map(this::toResponse));
    }

    @Transactional
    public GameResponse updateGame(Long id, GameRequest request) {
        Game game = findById(id);
        if (request.getTitle() != null) game.setTitle(request.getTitle());
        if (request.getGenre() != null) game.setGenre(request.getGenre());
        if (request.getPlatform() != null) game.setPlatform(request.getPlatform());
        if (request.getCoverImageUrl() != null) game.setCoverImageUrl(request.getCoverImageUrl());
        if (request.getDescription() != null) game.setDescription(request.getDescription());
        if (request.getReleaseYear() != null) game.setReleaseYear(request.getReleaseYear());
        if (request.getDeveloper() != null) game.setDeveloper(request.getDeveloper());
        if (request.getPublisher() != null) game.setPublisher(request.getPublisher());
        return toResponse(gameRepository.save(game));
    }

    @Transactional
    public void deleteGame(Long id) {
        gameRepository.delete(findById(id));
    }

    public Game findById(Long id) {
        return gameRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Game", id));
    }

    public GameResponse toResponse(Game g) {
        Double avgRating = reviewRepository.findAverageRatingByGame(g);
        long reviewCount = reviewRepository.countByGame(g);
        return GameResponse.builder()
            .id(g.getId()).title(g.getTitle()).genre(g.getGenre()).platform(g.getPlatform())
            .coverImageUrl(g.getCoverImageUrl()).description(g.getDescription())
            .releaseYear(g.getReleaseYear()).developer(g.getDeveloper()).publisher(g.getPublisher())
            .averageRating(avgRating).reviewCount(reviewCount).createdAt(g.getCreatedAt()).build();
    }

    public GameSummaryResponse toSummary(Game g) {
        return GameSummaryResponse.builder()
            .id(g.getId()).title(g.getTitle()).genre(g.getGenre())
            .platform(g.getPlatform()).coverImageUrl(g.getCoverImageUrl()).build();
    }
}
