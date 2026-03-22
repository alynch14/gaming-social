package com.gamingsocial.service;

import com.gamingsocial.dto.request.ReviewRequest;
import com.gamingsocial.dto.response.PagedResponse;
import com.gamingsocial.dto.response.ReviewResponse;
import com.gamingsocial.exception.BadRequestException;
import com.gamingsocial.exception.DuplicateResourceException;
import com.gamingsocial.exception.ResourceNotFoundException;
import com.gamingsocial.exception.UnauthorizedException;
import com.gamingsocial.model.Game;
import com.gamingsocial.model.Review;
import com.gamingsocial.model.User;
import com.gamingsocial.model.enums.NotificationType;
import com.gamingsocial.repository.ReviewRepository;
import com.gamingsocial.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final SecurityUtils securityUtils;
    private final UserService userService;
    private final GameService gameService;
    private final NotificationService notificationService;

    @Transactional
    public ReviewResponse createReview(Long gameId, ReviewRequest request) {
        User user = securityUtils.getCurrentUser();
        Game game = gameService.findById(gameId);

        if (reviewRepository.findByUserAndGame(user, game).isPresent()) {
            throw new DuplicateResourceException("You have already reviewed this game");
        }

        Review review = Review.builder()
            .user(user).game(game).rating(request.getRating()).content(request.getContent()).build();

        return toResponse(reviewRepository.save(review), user);
    }

    @Transactional
    public ReviewResponse updateReview(Long reviewId, ReviewRequest request) {
        User user = securityUtils.getCurrentUser();
        Review review = findById(reviewId);
        if (!review.getUser().getId().equals(user.getId())) throw new UnauthorizedException("Not your review");
        review.setRating(request.getRating());
        if (request.getContent() != null) review.setContent(request.getContent());
        return toResponse(reviewRepository.save(review), user);
    }

    @Transactional
    public void deleteReview(Long reviewId) {
        User user = securityUtils.getCurrentUser();
        Review review = findById(reviewId);
        if (!review.getUser().getId().equals(user.getId()) && !user.getRole().name().equals("ADMIN")) {
            throw new UnauthorizedException("Not authorized");
        }
        reviewRepository.delete(review);
    }

    @Transactional
    public ReviewResponse voteHelpful(Long reviewId) {
        User user = securityUtils.getCurrentUser();
        Review review = findById(reviewId);
        if (review.getUser().getId().equals(user.getId())) throw new BadRequestException("Cannot vote your own review");
        review.getHelpfulVoters().add(user);
        Review saved = reviewRepository.save(review);
        notificationService.createNotification(review.getUser(), user, NotificationType.REVIEW_HELPFUL_VOTE,
            user.getUsername() + " found your review helpful", reviewId, "REVIEW");
        return toResponse(saved, user);
    }

    @Transactional
    public ReviewResponse removeHelpfulVote(Long reviewId) {
        User user = securityUtils.getCurrentUser();
        Review review = findById(reviewId);
        review.getHelpfulVoters().remove(user);
        return toResponse(reviewRepository.save(review), user);
    }

    public PagedResponse<ReviewResponse> getGameReviews(Long gameId, Pageable pageable) {
        User currentUser = getCurrentUserOrNull();
        Game game = gameService.findById(gameId);
        Page<Review> page = reviewRepository.findByGameOrderByCreatedAtDesc(game, pageable);
        return PagedResponse.from(page.map(r -> toResponse(r, currentUser)));
    }

    public PagedResponse<ReviewResponse> getUserReviews(Long userId, Pageable pageable) {
        User currentUser = getCurrentUserOrNull();
        User author = userService.findUserById(userId);
        Page<Review> page = reviewRepository.findByUserOrderByCreatedAtDesc(author, pageable);
        return PagedResponse.from(page.map(r -> toResponse(r, currentUser)));
    }

    private Review findById(Long id) {
        return reviewRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Review", id));
    }

    private ReviewResponse toResponse(Review r, User currentUser) {
        boolean voted = currentUser != null && r.getHelpfulVoters().contains(currentUser);
        return ReviewResponse.builder()
            .id(r.getId()).user(userService.toSummary(r.getUser()))
            .game(gameService.toSummary(r.getGame()))
            .rating(r.getRating()).content(r.getContent())
            .helpfulVotes(r.getHelpfulVoters().size()).hasVotedHelpful(voted)
            .createdAt(r.getCreatedAt()).updatedAt(r.getUpdatedAt()).build();
    }

    private User getCurrentUserOrNull() {
        try { return securityUtils.getCurrentUser(); } catch (Exception e) { return null; }
    }
}
