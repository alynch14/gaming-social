package com.gamingsocial.service;

import com.gamingsocial.dto.request.PostRequest;
import com.gamingsocial.dto.response.PagedResponse;
import com.gamingsocial.dto.response.PostResponse;
import com.gamingsocial.exception.ResourceNotFoundException;
import com.gamingsocial.exception.UnauthorizedException;
import com.gamingsocial.model.Game;
import com.gamingsocial.model.Post;
import com.gamingsocial.model.User;
import com.gamingsocial.model.enums.NotificationType;
import com.gamingsocial.repository.GameRepository;
import com.gamingsocial.repository.PostRepository;
import com.gamingsocial.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;
    private final GameRepository gameRepository;
    private final SecurityUtils securityUtils;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public PostResponse createPost(PostRequest request) {
        User user = securityUtils.getCurrentUser();
        Game game = request.getGameId() != null ?
            gameRepository.findById(request.getGameId()).orElseThrow(() -> new ResourceNotFoundException("Game", request.getGameId())) : null;

        Post post = Post.builder()
            .author(user).content(request.getContent())
            .imageUrl(request.getImageUrl()).game(game).build();

        return toResponse(postRepository.save(post), user);
    }

    public PostResponse getPost(Long id) {
        User currentUser = getCurrentUserOrNull();
        Post post = findById(id);
        return toResponse(post, currentUser);
    }

    @Transactional
    public PostResponse updatePost(Long postId, PostRequest request) {
        User user = securityUtils.getCurrentUser();
        Post post = findById(postId);
        if (!post.getAuthor().getId().equals(user.getId())) throw new UnauthorizedException("Not your post");

        post.setContent(request.getContent());
        if (request.getImageUrl() != null) post.setImageUrl(request.getImageUrl());
        if (request.getGameId() != null) {
            Game game = gameRepository.findById(request.getGameId())
                .orElseThrow(() -> new ResourceNotFoundException("Game", request.getGameId()));
            post.setGame(game);
        }
        return toResponse(postRepository.save(post), user);
    }

    @Transactional
    public void deletePost(Long postId) {
        User user = securityUtils.getCurrentUser();
        Post post = findById(postId);
        if (!post.getAuthor().getId().equals(user.getId()) && !user.getRole().name().equals("ADMIN")) {
            throw new UnauthorizedException("Not authorized to delete this post");
        }
        postRepository.delete(post);
    }

    @Transactional
    public PostResponse likePost(Long postId) {
        User user = securityUtils.getCurrentUser();
        Post post = findById(postId);
        post.getLikes().add(user);
        Post saved = postRepository.save(post);

        if (!post.getAuthor().getId().equals(user.getId())) {
            notificationService.createNotification(post.getAuthor(), user, NotificationType.POST_LIKE,
                user.getUsername() + " liked your post", postId, "POST");
        }
        return toResponse(saved, user);
    }

    @Transactional
    public PostResponse unlikePost(Long postId) {
        User user = securityUtils.getCurrentUser();
        Post post = findById(postId);
        post.getLikes().remove(user);
        return toResponse(postRepository.save(post), user);
    }

    public PagedResponse<PostResponse> getFeed(Pageable pageable) {
        User user = securityUtils.getCurrentUser();
        List<User> following = new ArrayList<>(user.getFollowing());
        following.add(user);
        Page<Post> page = postRepository.findFeedForUser(following, pageable);
        return PagedResponse.from(page.map(p -> toResponse(p, user)));
    }

    public PagedResponse<PostResponse> getPostsByUser(Long userId, Pageable pageable) {
        User currentUser = getCurrentUserOrNull();
        User author = userService.findUserById(userId);
        Page<Post> page = postRepository.findByAuthorOrderByCreatedAtDesc(author, pageable);
        return PagedResponse.from(page.map(p -> toResponse(p, currentUser)));
    }

    public PagedResponse<PostResponse> getPostsByGame(Long gameId, Pageable pageable) {
        User currentUser = getCurrentUserOrNull();
        Game game = gameRepository.findById(gameId).orElseThrow(() -> new ResourceNotFoundException("Game", gameId));
        Page<Post> page = postRepository.findByGameOrderByCreatedAtDesc(game, pageable);
        return PagedResponse.from(page.map(p -> toResponse(p, currentUser)));
    }

    public PagedResponse<PostResponse> searchPosts(String query, Pageable pageable) {
        User currentUser = getCurrentUserOrNull();
        Page<Post> page = postRepository.searchPosts(query, pageable);
        return PagedResponse.from(page.map(p -> toResponse(p, currentUser)));
    }

    public Post findById(Long id) {
        return postRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Post", id));
    }

    public PostResponse toResponse(Post post, User currentUser) {
        boolean isLiked = currentUser != null && post.getLikes().contains(currentUser);
        return PostResponse.builder()
            .id(post.getId()).author(userService.toSummary(post.getAuthor()))
            .content(post.getContent()).imageUrl(post.getImageUrl())
            .game(post.getGame() != null ? toGameSummary(post.getGame()) : null)
            .likesCount(post.getLikes().size()).commentsCount(post.getComments().size())
            .isLiked(isLiked).createdAt(post.getCreatedAt()).updatedAt(post.getUpdatedAt()).build();
    }

    private com.gamingsocial.dto.response.GameSummaryResponse toGameSummary(Game g) {
        return com.gamingsocial.dto.response.GameSummaryResponse.builder()
            .id(g.getId()).title(g.getTitle()).genre(g.getGenre())
            .platform(g.getPlatform()).coverImageUrl(g.getCoverImageUrl()).build();
    }

    private User getCurrentUserOrNull() {
        try { return securityUtils.getCurrentUser(); } catch (Exception e) { return null; }
    }
}
