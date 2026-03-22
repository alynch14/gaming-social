package com.gamingsocial.service;

import com.gamingsocial.dto.response.NotificationResponse;
import com.gamingsocial.dto.response.PagedResponse;
import com.gamingsocial.dto.response.UserSummaryResponse;
import com.gamingsocial.exception.ResourceNotFoundException;
import com.gamingsocial.exception.UnauthorizedException;
import com.gamingsocial.model.Notification;
import com.gamingsocial.model.User;
import com.gamingsocial.model.enums.NotificationType;
import com.gamingsocial.repository.NotificationRepository;
import com.gamingsocial.repository.UserRepository;
import com.gamingsocial.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final SecurityUtils securityUtils;
    private final SimpMessagingTemplate messagingTemplate;

    @Async
    @Transactional
    public void createNotification(User recipient, User sender, NotificationType type,
                                    String content, Long referenceId, String referenceType) {
        if (recipient.getId().equals(sender != null ? sender.getId() : -1L)) return;

        Notification notification = Notification.builder()
            .recipient(recipient).sender(sender).type(type)
            .content(content).referenceId(referenceId).referenceType(referenceType).build();

        notification = notificationRepository.save(notification);

        // Push via WebSocket
        try {
            messagingTemplate.convertAndSendToUser(
                recipient.getUsername(), "/queue/notifications", toResponse(notification));
        } catch (Exception ignored) {}
    }

    public PagedResponse<NotificationResponse> getMyNotifications(Pageable pageable) {
        User user = securityUtils.getCurrentUser();
        Page<Notification> page = notificationRepository.findByRecipientOrderByCreatedAtDesc(user, pageable);
        return PagedResponse.from(page.map(this::toResponse));
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        User user = securityUtils.getCurrentUser();
        Notification n = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new ResourceNotFoundException("Notification", notificationId));
        if (!n.getRecipient().getId().equals(user.getId())) throw new UnauthorizedException("Not your notification");
        n.setIsRead(true);
        notificationRepository.save(n);
    }

    @Transactional
    public void markAllAsRead() {
        User user = securityUtils.getCurrentUser();
        notificationRepository.markAllAsReadForUser(user);
    }

    public long getUnreadCount() {
        return notificationRepository.countByRecipientAndIsReadFalse(securityUtils.getCurrentUser());
    }

    public NotificationResponse toResponse(Notification n) {
        UserSummaryResponse senderSummary = n.getSender() == null ? null :
            UserSummaryResponse.builder().id(n.getSender().getId()).username(n.getSender().getUsername())
                .avatarUrl(n.getSender().getAvatarUrl()).gamerTag(n.getSender().getGamerTag())
                .level(n.getSender().getLevel()).build();
        return NotificationResponse.builder()
            .id(n.getId()).sender(senderSummary).type(n.getType().name())
            .content(n.getContent()).isRead(n.getIsRead())
            .referenceId(n.getReferenceId()).referenceType(n.getReferenceType())
            .createdAt(n.getCreatedAt()).build();
    }
}
