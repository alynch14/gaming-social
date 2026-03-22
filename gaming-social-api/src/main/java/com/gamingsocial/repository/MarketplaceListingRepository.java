package com.gamingsocial.repository;
import com.gamingsocial.model.MarketplaceListing;
import com.gamingsocial.model.User;
import com.gamingsocial.model.enums.ListingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MarketplaceListingRepository extends JpaRepository<MarketplaceListing, Long> {
    Page<MarketplaceListing> findByStatusOrderByCreatedAtDesc(ListingStatus status, Pageable pageable);
    Page<MarketplaceListing> findBySellerAndStatusOrderByCreatedAtDesc(User seller, ListingStatus status, Pageable pageable);
    Page<MarketplaceListing> findBySellerOrderByCreatedAtDesc(User seller, Pageable pageable);

    @Query("SELECT ml FROM MarketplaceListing ml WHERE ml.status = 'ACTIVE' AND (LOWER(ml.title) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(ml.description) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<MarketplaceListing> searchActive(@Param("q") String query, Pageable pageable);

    @Query("SELECT ml FROM MarketplaceListing ml JOIN ml.userGame ug JOIN ug.game g WHERE ml.status = 'ACTIVE' AND LOWER(g.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    Page<MarketplaceListing> findActiveByGameTitle(@Param("title") String title, Pageable pageable);
}
