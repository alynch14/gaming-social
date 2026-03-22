package com.gamingsocial.service;

import com.gamingsocial.dto.request.GameRequest;
import com.gamingsocial.dto.request.GameSubmissionRequest;
import com.gamingsocial.dto.request.SubmissionReviewRequest;
import com.gamingsocial.dto.response.GameSubmissionResponse;
import com.gamingsocial.dto.response.PagedResponse;
import com.gamingsocial.dto.response.UserSummaryResponse;
import com.gamingsocial.exception.BadRequestException;
import com.gamingsocial.exception.ResourceNotFoundException;
import com.gamingsocial.exception.UnauthorizedException;
import com.gamingsocial.model.Game;
import com.gamingsocial.model.GameSubmission;
import com.gamingsocial.model.User;
import com.gamingsocial.model.enums.NotificationType;
import com.gamingsocial.model.enums.SubmissionStatus;
import com.gamingsocial.repository.GameRepository;
import com.gamingsocial.repository.GameSubmissionRepository;
import com.gamingsocial.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GameSubmissionService {

    private final GameSubmissionRepository submissionRepository;
    private final GameRepository gameRepository;
    private final SecurityUtils securityUtils;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public GameSubmissionResponse submit(GameSubmissionRequest request) {
        User user = securityUtils.getCurrentUser();
        GameSubmission submission = GameSubmission.builder()
            .submittedBy(user)
            .title(request.getTitle())
            .genre(request.getGenre())
            .platform(request.getPlatform())
            .developer(request.getDeveloper())
            .publisher(request.getPublisher())
            .releaseYear(request.getReleaseYear())
            .coverImageUrl(request.getCoverImageUrl())
            .description(request.getDescription())
            .build();
        return toResponse(submissionRepository.save(submission));
    }

    public PagedResponse<GameSubmissionResponse> getMySubmissions(Pageable pageable) {
        User user = securityUtils.getCurrentUser();
        return PagedResponse.from(
            submissionRepository.findBySubmittedByOrderByCreatedAtDesc(user, pageable)
                .map(this::toResponse));
    }

    // Admin-only methods
    public PagedResponse<GameSubmissionResponse> getPendingSubmissions(Pageable pageable) {
        return PagedResponse.from(
            submissionRepository.findByStatus(SubmissionStatus.PENDING, pageable)
                .map(this::toResponse));
    }

    public PagedResponse<GameSubmissionResponse> getAllSubmissions(Pageable pageable) {
        return PagedResponse.from(
            submissionRepository.findAll(pageable).map(this::toResponse));
    }

    @Transactional
    public GameSubmissionResponse approve(Long submissionId, SubmissionReviewRequest request) {
        User admin = securityUtils.getCurrentUser();
        GameSubmission submission = findById(submissionId);

        if (submission.getStatus() != SubmissionStatus.PENDING) {
            throw new BadRequestException("Submission has already been reviewed");
        }

        // Create the actual game from the submission
        Game game = Game.builder()
            .title(submission.getTitle())
            .genre(submission.getGenre())
            .platform(submission.getPlatform())
            .developer(submission.getDeveloper())
            .publisher(submission.getPublisher())
            .releaseYear(submission.getReleaseYear())
            .coverImageUrl(submission.getCoverImageUrl())
            .description(submission.getDescription())
            .build();
        gameRepository.save(game);

        submission.setStatus(SubmissionStatus.APPROVED);
        submission.setReviewNote(request != null ? request.getReviewNote() : null);
        submission.setReviewedBy(admin);

        notificationService.createNotification(
            submission.getSubmittedBy(), admin, NotificationType.ACHIEVEMENT_UNLOCKED,
            "Your game submission \"" + submission.getTitle() + "\" was approved and added to the catalog!",
            game.getId(), "GAME"
        );

        return toResponse(submissionRepository.save(submission));
    }

    @Transactional
    public GameSubmissionResponse reject(Long submissionId, SubmissionReviewRequest request) {
        User admin = securityUtils.getCurrentUser();
        GameSubmission submission = findById(submissionId);

        if (submission.getStatus() != SubmissionStatus.PENDING) {
            throw new BadRequestException("Submission has already been reviewed");
        }

        submission.setStatus(SubmissionStatus.REJECTED);
        submission.setReviewNote(request != null ? request.getReviewNote() : null);
        submission.setReviewedBy(admin);

        notificationService.createNotification(
            submission.getSubmittedBy(), admin, NotificationType.ACHIEVEMENT_UNLOCKED,
            "Your game submission \"" + submission.getTitle() + "\" was not approved." +
                (request != null && request.getReviewNote() != null ? " Reason: " + request.getReviewNote() : ""),
            submissionId, "SUBMISSION"
        );

        return toResponse(submissionRepository.save(submission));
    }

    private GameSubmission findById(Long id) {
        return submissionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Submission", id));
    }

    public GameSubmissionResponse toResponse(GameSubmission s) {
        UserSummaryResponse reviewer = s.getReviewedBy() != null
            ? userService.toSummary(s.getReviewedBy()) : null;
        return GameSubmissionResponse.builder()
            .id(s.getId())
            .submittedBy(userService.toSummary(s.getSubmittedBy()))
            .title(s.getTitle()).genre(s.getGenre()).platform(s.getPlatform())
            .developer(s.getDeveloper()).publisher(s.getPublisher())
            .releaseYear(s.getReleaseYear()).coverImageUrl(s.getCoverImageUrl())
            .description(s.getDescription())
            .status(s.getStatus().name())
            .reviewNote(s.getReviewNote()).reviewedBy(reviewer)
            .createdAt(s.getCreatedAt()).updatedAt(s.getUpdatedAt())
            .build();
    }
}
