package com.gamingsocial.repository;
import com.gamingsocial.model.Game;
import com.gamingsocial.model.Review;
import com.gamingsocial.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    Optional<Review> findByUserAndGame(User user, Game game);
    Page<Review> findByGameOrderByCreatedAtDesc(Game game, Pageable pageable);
    Page<Review> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.game = :game")
    Double findAverageRatingByGame(@Param("game") Game game);
    long countByGame(Game game);
}
