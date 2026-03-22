package com.gamingsocial.repository;
import com.gamingsocial.model.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    List<Achievement> findByCategory(String category);
    Optional<Achievement> findByName(String name);
    List<Achievement> findByCriteriaTypeIsNotNull();
}
