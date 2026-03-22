package com.gamingsocial.repository;
import com.gamingsocial.model.Game;
import com.gamingsocial.model.User;
import com.gamingsocial.model.UserGame;
import com.gamingsocial.model.enums.BacklogStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserGameRepository extends JpaRepository<UserGame, Long> {
    Optional<UserGame> findByUserAndGame(User user, Game game);
    Page<UserGame> findByUser(User user, Pageable pageable);
    Page<UserGame> findByUserAndStatus(User user, BacklogStatus status, Pageable pageable);
    long countByUserAndStatus(User user, BacklogStatus status);
    long countByUser(User user);

    @Query("SELECT AVG(ug.userRating) FROM UserGame ug WHERE ug.game = :game AND ug.userRating IS NOT NULL")
    Double findAverageRatingForGame(@Param("game") Game game);
}
