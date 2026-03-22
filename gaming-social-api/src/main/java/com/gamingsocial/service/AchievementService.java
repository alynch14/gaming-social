package com.gamingsocial.service;

import com.gamingsocial.dto.response.AchievementResponse;
import com.gamingsocial.exception.BadRequestException;
import com.gamingsocial.exception.ResourceNotFoundException;
import com.gamingsocial.model.Achievement;
import com.gamingsocial.model.User;
import com.gamingsocial.model.UserAchievement;
import com.gamingsocial.model.enums.BacklogStatus;
import com.gamingsocial.model.enums.NotificationType;
import com.gamingsocial.repository.AchievementRepository;
import com.gamingsocial.repository.UserAchievementRepository;
import com.gamingsocial.repository.UserGameRepository;
import com.gamingsocial.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AchievementService {

    private final AchievementRepository achievementRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final UserGameRepository userGameRepository;
    private final SecurityUtils securityUtils;
    private final UserService userService;
    private final NotificationService notificationService;

    public List<AchievementResponse> getAllAchievements() {
        User user = getCurrentUserOrNull();
        return achievementRepository.findAll().stream()
            .filter(a -> !a.getIsSecret() || isUnlocked(user, a))
            .map(a -> toResponse(a, user))
            .collect(Collectors.toList());
    }

    public List<AchievementResponse> getUserAchievements(Long userId) {
        User profile = userService.findUserById(userId);
        User viewer = getCurrentUserOrNull();
        return userAchievementRepository.findByUserOrderByUnlockedAtDesc(profile)
            .stream().map(ua -> toResponse(ua.getAchievement(), viewer, ua))
            .collect(Collectors.toList());
    }

    @Transactional
    public AchievementResponse awardAchievement(Long userId, Long achievementId) {
        User user = userService.findUserById(userId);
        Achievement achievement = achievementRepository.findById(achievementId)
            .orElseThrow(() -> new ResourceNotFoundException("Achievement", achievementId));

        if (userAchievementRepository.existsByUserAndAchievement(user, achievement)) {
            throw new BadRequestException("User already has this achievement");
        }

        UserAchievement ua = userAchievementRepository.save(
            UserAchievement.builder().user(user).achievement(achievement).build());

        // Award XP
        user.setXp(user.getXp() + achievement.getXpReward());
        updateLevel(user);

        notificationService.createNotification(user, null, NotificationType.ACHIEVEMENT_UNLOCKED,
            "You earned the \"" + achievement.getName() + "\" achievement!", achievement.getId(), "ACHIEVEMENT");

        return toResponse(achievement, user, ua);
    }

    @Async
    @Transactional
    public void checkAndAwardAchievements(User user) {
        List<Achievement> criteria = achievementRepository.findByCriteriaTypeIsNotNull();
        for (Achievement a : criteria) {
            if (userAchievementRepository.existsByUserAndAchievement(user, a)) continue;
            if (meetsCriteria(user, a)) {
                try { awardAchievement(user.getId(), a.getId()); }
                catch (Exception e) { log.warn("Could not award achievement {}: {}", a.getName(), e.getMessage()); }
            }
        }
    }

    private boolean meetsCriteria(User user, Achievement a) {
        return switch (a.getCriteriaType()) {
            case "GAMES_COMPLETED" -> userGameRepository.countByUserAndStatus(user, BacklogStatus.COMPLETED) >= a.getCriteriaValue();
            case "ACHIEVEMENTS_COUNT" -> userAchievementRepository.countByUser(user) >= a.getCriteriaValue();
            default -> false;
        };
    }

    private boolean isUnlocked(User user, Achievement a) {
        if (user == null) return false;
        return userAchievementRepository.existsByUserAndAchievement(user, a);
    }

    private AchievementResponse toResponse(Achievement a, User viewer) {
        return toResponse(a, viewer, null);
    }

    private AchievementResponse toResponse(Achievement a, User viewer,
                                             UserAchievement ua) {
        boolean unlocked = ua != null || (viewer != null && userAchievementRepository.existsByUserAndAchievement(viewer, a));
        return AchievementResponse.builder()
            .id(a.getId()).name(a.getName()).description(a.getDescription())
            .iconUrl(a.getIconUrl()).badgeColor(a.getBadgeColor()).category(a.getCategory())
            .xpReward(a.getXpReward()).isSecret(a.getIsSecret())
            .unlocked(unlocked).unlockedAt(ua != null ? ua.getUnlockedAt() : null).build();
    }

    private void updateLevel(User user) {
        long xp = user.getXp();
        int level = (int) Math.floor(Math.sqrt(xp / 100.0)) + 1;
        user.setLevel(Math.max(1, level));
    }

    private User getCurrentUserOrNull() {
        try { return securityUtils.getCurrentUser(); } catch (Exception e) { return null; }
    }
}
