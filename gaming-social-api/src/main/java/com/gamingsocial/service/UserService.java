package com.gamingsocial.service;

import com.gamingsocial.dto.request.UpdateProfileRequest;
import com.gamingsocial.dto.response.PagedResponse;
import com.gamingsocial.dto.response.UserResponse;
import com.gamingsocial.dto.response.UserSummaryResponse;
import com.gamingsocial.exception.BadRequestException;
import com.gamingsocial.exception.ResourceNotFoundException;
import com.gamingsocial.model.User;
import com.gamingsocial.model.enums.NotificationType;
import com.gamingsocial.repository.UserRepository;
import com.gamingsocial.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;
    private final NotificationService notificationService;

    public UserResponse getUserById(Long id) {
        User currentUser = getCurrentUserOrNull();
        User user = findUserById(id);
        return toUserResponse(user, currentUser);
    }

    public UserResponse getUserByUsername(String username) {
        User currentUser = getCurrentUserOrNull();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return toUserResponse(user, currentUser);
    }

    public UserResponse getMe() {
        User user = securityUtils.getCurrentUser();
        return toUserResponse(user, user);
    }

    @Transactional
    public UserResponse updateProfile(UpdateProfileRequest request) {
        User user = securityUtils.getCurrentUser();
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getGamerTag() != null) user.setGamerTag(request.getGamerTag());
        if (request.getAvatarUrl() != null) user.setAvatarUrl(request.getAvatarUrl());
        return toUserResponse(userRepository.save(user), user);
    }

    @Transactional
    public void followUser(Long targetUserId) {
        User currentUser = securityUtils.getCurrentUser();
        User target = findUserById(targetUserId);

        if (currentUser.getId().equals(targetUserId)) {
            throw new BadRequestException("Cannot follow yourself");
        }
        if (currentUser.getFollowing().contains(target)) {
            throw new BadRequestException("Already following this user");
        }

        target.getFollowers().add(currentUser);
        userRepository.save(target);
        notificationService.createNotification(target, currentUser, NotificationType.NEW_FOLLOWER,
            currentUser.getUsername() + " started following you", currentUser.getId(), "USER");
    }

    @Transactional
    public void unfollowUser(Long targetUserId) {
        User currentUser = securityUtils.getCurrentUser();
        User target = findUserById(targetUserId);
        target.getFollowers().remove(currentUser);
        userRepository.save(target);
    }

    public PagedResponse<UserResponse> getFollowers(Long userId, Pageable pageable) {
        User currentUser = getCurrentUserOrNull();
        User user = findUserById(userId);
        List<User> followers = user.getFollowers().stream().toList();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), followers.size());
        List<UserResponse> content = followers.subList(start, end)
            .stream().map(f -> toUserResponse(f, currentUser)).collect(Collectors.toList());
        Page<UserResponse> page = new PageImpl<>(content, pageable, followers.size());
        return PagedResponse.from(page);
    }

    public PagedResponse<UserResponse> getFollowing(Long userId, Pageable pageable) {
        User currentUser = getCurrentUserOrNull();
        User user = findUserById(userId);
        List<User> following = user.getFollowing().stream().toList();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), following.size());
        List<UserResponse> content = following.subList(start, end)
            .stream().map(f -> toUserResponse(f, currentUser)).collect(Collectors.toList());
        Page<UserResponse> page = new PageImpl<>(content, pageable, following.size());
        return PagedResponse.from(page);
    }

    public User findUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    public UserSummaryResponse toSummary(User user) {
        return UserSummaryResponse.builder()
            .id(user.getId()).username(user.getUsername())
            .avatarUrl(user.getAvatarUrl()).gamerTag(user.getGamerTag())
            .level(user.getLevel()).build();
    }

    public UserResponse toUserResponse(User user, User currentUser) {
        boolean isFollowing = currentUser != null && !currentUser.getId().equals(user.getId())
            && user.getFollowers().contains(currentUser);
        return UserResponse.builder()
            .id(user.getId()).username(user.getUsername()).email(user.getEmail())
            .bio(user.getBio()).avatarUrl(user.getAvatarUrl()).gamerTag(user.getGamerTag())
            .role(user.getRole().name()).level(user.getLevel()).xp(user.getXp())
            .followersCount(user.getFollowers().size()).followingCount(user.getFollowing().size())
            .isFollowing(isFollowing).isBanned(user.getIsBanned()).createdAt(user.getCreatedAt()).build();
    }

    private User getCurrentUserOrNull() {
        try { return securityUtils.getCurrentUser(); } catch (Exception e) { return null; }
    }
}
