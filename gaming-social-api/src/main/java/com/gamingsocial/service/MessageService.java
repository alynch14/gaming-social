package com.gamingsocial.service;

import com.gamingsocial.dto.request.MessageRequest;
import com.gamingsocial.dto.response.MessageResponse;
import com.gamingsocial.dto.response.UserSummaryResponse;
import com.gamingsocial.model.Message;
import com.gamingsocial.model.User;
import com.gamingsocial.model.enums.NotificationType;
import com.gamingsocial.repository.MessageRepository;
import com.gamingsocial.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MessageService {

    private final MessageRepository messageRepository;
    private final SecurityUtils securityUtils;
    private final UserService userService;
    private final NotificationService notificationService;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public MessageResponse sendMessage(Long receiverId, MessageRequest request) {
        User sender = securityUtils.getCurrentUser();
        User receiver = userService.findUserById(receiverId);

        Message message = Message.builder()
            .sender(sender).receiver(receiver).content(request.getContent()).build();
        message = messageRepository.save(message);

        MessageResponse response = toResponse(message);

        // Real-time delivery via WebSocket
        messagingTemplate.convertAndSendToUser(receiver.getUsername(), "/queue/messages", response);

        notificationService.createNotification(receiver, sender, NotificationType.DIRECT_MESSAGE,
            sender.getUsername() + " sent you a message", sender.getId(), "USER");

        return response;
    }

    public List<MessageResponse> getConversation(Long otherUserId) {
        User user = securityUtils.getCurrentUser();
        User other = userService.findUserById(otherUserId);
        return messageRepository.findConversation(user, other)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public List<MessageResponse> getAndMarkConversation(Long otherUserId) {
        User user = securityUtils.getCurrentUser();
        User other = userService.findUserById(otherUserId);
        messageRepository.markConversationAsRead(other, user);
        return messageRepository.findConversation(user, other)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<UserSummaryResponse> getConversationPartners() {
        User user = securityUtils.getCurrentUser();
        return messageRepository.findConversationPartners(user.getId())
            .stream().map(userService::toSummary).collect(Collectors.toList());
    }

    public long getUnreadCount() {
        return messageRepository.countByReceiverAndIsReadFalse(securityUtils.getCurrentUser());
    }

    private MessageResponse toResponse(Message m) {
        return MessageResponse.builder()
            .id(m.getId()).sender(userService.toSummary(m.getSender()))
            .receiver(userService.toSummary(m.getReceiver()))
            .content(m.getContent()).isRead(m.getIsRead()).createdAt(m.getCreatedAt()).build();
    }
}
