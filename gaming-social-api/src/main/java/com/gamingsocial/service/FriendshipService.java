package com.gamingsocial.service;

import com.gamingsocial.dto.response.FriendshipResponse;
import com.gamingsocial.dto.response.UserResponse;
import com.gamingsocial.exception.BadRequestException;
import com.gamingsocial.exception.ResourceNotFoundException;
import com.gamingsocial.exception.UnauthorizedException;
import com.gamingsocial.model.Friendship;
import com.gamingsocial.model.User;
import com.gamingsocial.model.enums.FriendshipStatus;
import com.gamingsocial.model.enums.NotificationType;
import com.gamingsocial.repository.FriendshipRepository;
import com.gamingsocial.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final SecurityUtils securityUtils;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public FriendshipResponse sendFriendRequest(Long addresseeId) {
        User requester = securityUtils.getCurrentUser();
        User addressee = userService.findUserById(addresseeId);

        if (requester.getId().equals(addresseeId)) throw new BadRequestException("Cannot friend yourself");

        if (friendshipRepository.existsByRequesterAndAddressee(requester, addressee) ||
            friendshipRepository.existsByRequesterAndAddressee(addressee, requester)) {
            throw new BadRequestException("Friend request already exists");
        }

        Friendship friendship = Friendship.builder()
            .requester(requester).addressee(addressee).build();
        friendship = friendshipRepository.save(friendship);

        notificationService.createNotification(addressee, requester, NotificationType.FRIEND_REQUEST,
            requester.getUsername() + " sent you a friend request", friendship.getId(), "FRIENDSHIP");

        return toResponse(friendship);
    }

    @Transactional
    public FriendshipResponse acceptFriendRequest(Long friendshipId) {
        User user = securityUtils.getCurrentUser();
        Friendship friendship = findById(friendshipId);

        if (!friendship.getAddressee().getId().equals(user.getId())) throw new UnauthorizedException("Not your request");
        if (friendship.getStatus() != FriendshipStatus.PENDING) throw new BadRequestException("Request is not pending");

        friendship.setStatus(FriendshipStatus.ACCEPTED);
        friendship = friendshipRepository.save(friendship);

        notificationService.createNotification(friendship.getRequester(), user, NotificationType.FRIEND_ACCEPTED,
            user.getUsername() + " accepted your friend request", friendship.getId(), "FRIENDSHIP");

        return toResponse(friendship);
    }

    @Transactional
    public void declineFriendRequest(Long friendshipId) {
        User user = securityUtils.getCurrentUser();
        Friendship friendship = findById(friendshipId);
        if (!friendship.getAddressee().getId().equals(user.getId()) &&
            !friendship.getRequester().getId().equals(user.getId())) {
            throw new UnauthorizedException("Not your request");
        }
        friendshipRepository.delete(friendship);
    }

    @Transactional
    public void blockUser(Long targetUserId) {
        User user = securityUtils.getCurrentUser();
        User target = userService.findUserById(targetUserId);

        Optional<Friendship> existing = friendshipRepository.findByRequesterAndAddressee(user, target);
        if (existing.isEmpty()) existing = friendshipRepository.findByRequesterAndAddressee(target, user);

        Friendship friendship = existing.orElseGet(() -> Friendship.builder().requester(user).addressee(target).build());
        friendship.setStatus(FriendshipStatus.BLOCKED);
        friendshipRepository.save(friendship);
    }

    @Transactional
    public void removeFriend(Long friendId) {
        User user = securityUtils.getCurrentUser();
        User friend = userService.findUserById(friendId);

        friendshipRepository.findByRequesterAndAddressee(user, friend)
            .or(() -> friendshipRepository.findByRequesterAndAddressee(friend, user))
            .ifPresent(friendshipRepository::delete);
    }

    public List<FriendshipResponse> getPendingRequests() {
        User user = securityUtils.getCurrentUser();
        return friendshipRepository.findByAddresseeAndStatus(user, FriendshipStatus.PENDING)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<UserResponse> getFriends() {
        User user = securityUtils.getCurrentUser();
        return friendshipRepository.findAllByUserAndStatus(user, FriendshipStatus.ACCEPTED)
            .stream()
            .map(f -> f.getRequester().getId().equals(user.getId()) ? f.getAddressee() : f.getRequester())
            .map(u -> userService.toUserResponse(u, user))
            .collect(Collectors.toList());
    }

    private Friendship findById(Long id) {
        return friendshipRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Friendship", id));
    }

    private FriendshipResponse toResponse(Friendship f) {
        return FriendshipResponse.builder()
            .id(f.getId()).requester(userService.toSummary(f.getRequester()))
            .addressee(userService.toSummary(f.getAddressee()))
            .status(f.getStatus().name()).createdAt(f.getCreatedAt()).build();
    }
}
