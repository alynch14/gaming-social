package com.gamingsocial.service;

import com.gamingsocial.dto.request.UserGameRequest;
import com.gamingsocial.dto.response.GameStatsResponse;
import com.gamingsocial.dto.response.PagedResponse;
import com.gamingsocial.dto.response.UserGameResponse;
import com.gamingsocial.exception.BadRequestException;
import com.gamingsocial.exception.ResourceNotFoundException;
import com.gamingsocial.exception.UnauthorizedException;
import com.gamingsocial.model.Game;
import com.gamingsocial.model.User;
import com.gamingsocial.model.UserGame;
import com.gamingsocial.model.enums.BacklogStatus;
import com.gamingsocial.repository.UserGameRepository;
import com.gamingsocial.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserGameService {

    private final UserGameRepository userGameRepository;
    private final SecurityUtils securityUtils;
    private final UserService userService;
    private final GameService gameService;

    @Transactional
    public UserGameResponse addGame(UserGameRequest request) {
        User user = securityUtils.getCurrentUser();
        Game game = gameService.findById(request.getGameId());

        if (userGameRepository.findByUserAndGame(user, game).isPresent()) {
            throw new BadRequestException("Game already in your library");
        }

        UserGame userGame = UserGame.builder()
            .user(user).game(game).status(request.getStatus())
            .hoursPlayed(request.getHoursPlayed()).userRating(request.getUserRating())
            .notes(request.getNotes()).build();

        return toResponse(userGameRepository.save(userGame));
    }

    @Transactional
    public UserGameResponse updateGame(Long userGameId, UserGameRequest request) {
        User user = securityUtils.getCurrentUser();
        UserGame userGame = findById(userGameId);
        if (!userGame.getUser().getId().equals(user.getId())) throw new UnauthorizedException("Not your entry");

        userGame.setStatus(request.getStatus());
        if (request.getHoursPlayed() != null) userGame.setHoursPlayed(request.getHoursPlayed());
        if (request.getUserRating() != null) userGame.setUserRating(request.getUserRating());
        if (request.getNotes() != null) userGame.setNotes(request.getNotes());
        return toResponse(userGameRepository.save(userGame));
    }

    @Transactional
    public void removeGame(Long userGameId) {
        User user = securityUtils.getCurrentUser();
        UserGame userGame = findById(userGameId);
        if (!userGame.getUser().getId().equals(user.getId())) throw new UnauthorizedException("Not your entry");
        userGameRepository.delete(userGame);
    }

    public PagedResponse<UserGameResponse> getLibrary(Long userId, BacklogStatus status, Pageable pageable) {
        User user = userService.findUserById(userId);
        if (status != null) {
            return PagedResponse.from(userGameRepository.findByUserAndStatus(user, status, pageable).map(this::toResponse));
        }
        return PagedResponse.from(userGameRepository.findByUser(user, pageable).map(this::toResponse));
    }

    public GameStatsResponse getStats(Long userId) {
        User user = userService.findUserById(userId);
        return GameStatsResponse.builder()
            .totalGames(userGameRepository.countByUser(user))
            .playing(userGameRepository.countByUserAndStatus(user, BacklogStatus.PLAYING))
            .completed(userGameRepository.countByUserAndStatus(user, BacklogStatus.COMPLETED))
            .backlog(userGameRepository.countByUserAndStatus(user, BacklogStatus.BACKLOG))
            .wishlist(userGameRepository.countByUserAndStatus(user, BacklogStatus.WISHLIST))
            .dropped(userGameRepository.countByUserAndStatus(user, BacklogStatus.DROPPED))
            .onHold(userGameRepository.countByUserAndStatus(user, BacklogStatus.ON_HOLD))
            .build();
    }

    public UserGame findById(Long id) {
        return userGameRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("UserGame", id));
    }

    public UserGameResponse toResponse(UserGame ug) {
        return UserGameResponse.builder()
            .id(ug.getId()).game(gameService.toSummary(ug.getGame()))
            .status(ug.getStatus().name()).hoursPlayed(ug.getHoursPlayed())
            .userRating(ug.getUserRating()).notes(ug.getNotes())
            .addedAt(ug.getAddedAt()).updatedAt(ug.getUpdatedAt()).build();
    }
}
