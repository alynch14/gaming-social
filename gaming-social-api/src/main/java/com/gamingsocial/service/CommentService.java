package com.gamingsocial.service;

import com.gamingsocial.dto.request.CommentRequest;
import com.gamingsocial.dto.response.CommentResponse;
import com.gamingsocial.dto.response.PagedResponse;
import com.gamingsocial.exception.ResourceNotFoundException;
import com.gamingsocial.exception.UnauthorizedException;
import com.gamingsocial.model.Comment;
import com.gamingsocial.model.Post;
import com.gamingsocial.model.User;
import com.gamingsocial.model.enums.NotificationType;
import com.gamingsocial.repository.CommentRepository;
import com.gamingsocial.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostService postService;
    private final SecurityUtils securityUtils;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public CommentResponse addComment(Long postId, CommentRequest request) {
        User user = securityUtils.getCurrentUser();
        Post post = postService.findById(postId);

        Comment comment = Comment.builder()
            .post(post).author(user).content(request.getContent()).build();

        comment = commentRepository.save(comment);

        if (!post.getAuthor().getId().equals(user.getId())) {
            notificationService.createNotification(post.getAuthor(), user, NotificationType.COMMENT_ON_POST,
                user.getUsername() + " commented on your post", postId, "POST");
        }
        return toResponse(comment, user);
    }

    public PagedResponse<CommentResponse> getComments(Long postId, Pageable pageable) {
        User currentUser = getCurrentUserOrNull();
        Post post = postService.findById(postId);
        Page<Comment> page = commentRepository.findByPostOrderByCreatedAtAsc(post, pageable);
        return PagedResponse.from(page.map(c -> toResponse(c, currentUser)));
    }

    @Transactional
    public CommentResponse updateComment(Long commentId, CommentRequest request) {
        User user = securityUtils.getCurrentUser();
        Comment comment = findById(commentId);
        if (!comment.getAuthor().getId().equals(user.getId())) throw new UnauthorizedException("Not your comment");
        comment.setContent(request.getContent());
        return toResponse(commentRepository.save(comment), user);
    }

    @Transactional
    public void deleteComment(Long commentId) {
        User user = securityUtils.getCurrentUser();
        Comment comment = findById(commentId);
        if (!comment.getAuthor().getId().equals(user.getId()) && !user.getRole().name().equals("ADMIN")) {
            throw new UnauthorizedException("Not authorized to delete this comment");
        }
        commentRepository.delete(comment);
    }

    @Transactional
    public CommentResponse likeComment(Long commentId) {
        User user = securityUtils.getCurrentUser();
        Comment comment = findById(commentId);
        comment.getLikes().add(user);
        Comment saved = commentRepository.save(comment);
        if (!comment.getAuthor().getId().equals(user.getId())) {
            notificationService.createNotification(comment.getAuthor(), user, NotificationType.COMMENT_LIKE,
                user.getUsername() + " liked your comment", commentId, "COMMENT");
        }
        return toResponse(saved, user);
    }

    @Transactional
    public CommentResponse unlikeComment(Long commentId) {
        User user = securityUtils.getCurrentUser();
        Comment comment = findById(commentId);
        comment.getLikes().remove(user);
        return toResponse(commentRepository.save(comment), user);
    }

    private Comment findById(Long id) {
        return commentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Comment", id));
    }

    private CommentResponse toResponse(Comment c, User currentUser) {
        boolean isLiked = currentUser != null && c.getLikes().contains(currentUser);
        return CommentResponse.builder()
            .id(c.getId()).author(userService.toSummary(c.getAuthor()))
            .content(c.getContent()).likesCount(c.getLikes().size())
            .isLiked(isLiked).createdAt(c.getCreatedAt()).updatedAt(c.getUpdatedAt()).build();
    }

    private User getCurrentUserOrNull() {
        try { return securityUtils.getCurrentUser(); } catch (Exception e) { return null; }
    }
}
