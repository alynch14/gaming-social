package com.gamingsocial.service;

import com.gamingsocial.dto.response.LeaderboardEntryResponse;
import com.gamingsocial.model.User;
import com.gamingsocial.model.enums.BacklogStatus;
import com.gamingsocial.repository.UserAchievementRepository;
import com.gamingsocial.repository.UserGameRepository;
import com.gamingsocial.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeaderboardService {

    private final UserRepository userRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final UserGameRepository userGameRepository;
    private final UserService userService;

    public List<LeaderboardEntryResponse> getTopByXp(int limit) {
        List<User> users = userRepository.findTopUsersByXp(PageRequest.of(0, limit));
        List<LeaderboardEntryResponse> result = new ArrayList<>();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            result.add(LeaderboardEntryResponse.builder()
                .rank(i + 1)
                .user(userService.toSummary(u))
                .xp(u.getXp()).level(u.getLevel())
                .achievementCount(userAchievementRepository.countByUser(u))
                .gamesCompleted(userGameRepository.countByUserAndStatus(u, BacklogStatus.COMPLETED))
                .build());
        }
        return result;
    }
}
