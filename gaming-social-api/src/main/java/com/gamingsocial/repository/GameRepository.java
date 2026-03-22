package com.gamingsocial.repository;
import com.gamingsocial.model.Game;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface GameRepository extends JpaRepository<Game, Long> {
    @Query("SELECT g FROM Game g WHERE LOWER(g.title) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(g.genre) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(g.platform) LIKE LOWER(CONCAT('%', :q, '%'))")
    Page<Game> search(@Param("q") String query, Pageable pageable);
    Page<Game> findByGenreIgnoreCase(String genre, Pageable pageable);
    Page<Game> findByPlatformIgnoreCase(String platform, Pageable pageable);
}
