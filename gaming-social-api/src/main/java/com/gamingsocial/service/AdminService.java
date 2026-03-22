package com.gamingsocial.service;

import com.gamingsocial.dto.request.UpdateUserRoleRequest;
import com.gamingsocial.dto.response.AdminStatsResponse;
import com.gamingsocial.dto.response.PagedResponse;
import com.gamingsocial.dto.response.UserResponse;
import com.gamingsocial.exception.BadRequestException;
import com.gamingsocial.exception.ResourceNotFoundException;
import com.gamingsocial.model.User;
import com.gamingsocial.model.enums.Role;
import com.gamingsocial.model.enums.SubmissionStatus;
import com.gamingsocial.repository.*;
import com.gamingsocial.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminService {

    private final UserRepository userRepository;
    private final GameRepository gameRepository;
    private final PostRepository postRepository;
    private final ReviewRepository reviewRepository;
    private final MarketplaceListingRepository listingRepository;
    private final GameSubmissionRepository submissionRepository;
    private final SecurityUtils securityUtils;
    private final UserService userService;

    public AdminStatsResponse getStats() {
        return AdminStatsResponse.builder()
            .totalUsers(userRepository.count())
            .totalGames(gameRepository.count())
            .totalPosts(postRepository.count())
            .totalReviews(reviewRepository.count())
            .pendingSubmissions(submissionRepository.countByStatus(SubmissionStatus.PENDING))
            .bannedUsers(userRepository.countByIsBannedTrue())
            .adminUsers(userRepository.countByRole(Role.ADMIN))
            .totalMarketplaceListings(listingRepository.count())
            .build();
    }

    public PagedResponse<UserResponse> getAllUsers(Pageable pageable) {
        User current = securityUtils.getCurrentUser();
        Page<User> page = userRepository.findAll(pageable);
        return PagedResponse.from(page.map(u -> userService.toUserResponse(u, current)));
    }

    public PagedResponse<UserResponse> searchUsers(String query, Pageable pageable) {
        User current = securityUtils.getCurrentUser();
        return PagedResponse.from(
            userRepository.searchUsers(query, pageable)
                .map(u -> userService.toUserResponse(u, current)));
    }

    @Transactional
    public UserResponse updateRole(Long userId, UpdateUserRoleRequest request) {
        User current = securityUtils.getCurrentUser();
        if (current.getId().equals(userId)) {
            throw new BadRequestException("Cannot change your own role");
        }
        User user = findUser(userId);
        user.setRole(request.getRole());
        User saved = userRepository.save(user);
        return userService.toUserResponse(saved, current);
    }

    @Transactional
    public UserResponse banUser(Long userId) {
        User current = securityUtils.getCurrentUser();
        if (current.getId().equals(userId)) {
            throw new BadRequestException("Cannot ban yourself");
        }
        User user = findUser(userId);
        if (Boolean.TRUE.equals(user.getIsBanned())) {
            throw new BadRequestException("User is already banned");
        }
        user.setIsBanned(true);
        return userService.toUserResponse(userRepository.save(user), current);
    }

    @Transactional
    public UserResponse unbanUser(Long userId) {
        User current = securityUtils.getCurrentUser();
        User user = findUser(userId);
        if (!Boolean.TRUE.equals(user.getIsBanned())) {
            throw new BadRequestException("User is not banned");
        }
        user.setIsBanned(false);
        return userService.toUserResponse(userRepository.save(user), current);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User current = securityUtils.getCurrentUser();
        if (current.getId().equals(userId)) {
            throw new BadRequestException("Cannot delete your own account this way");
        }
        userRepository.delete(findUser(userId));
    }

    public UserResponse getUserById(Long id) {
        User current = securityUtils.getCurrentUser();
        return userService.toUserResponse(findUser(id), current);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
