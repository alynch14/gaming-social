package com.gamingsocial.repository;
import com.gamingsocial.model.MarketplaceListing;
import com.gamingsocial.model.MarketplaceTransaction;
import com.gamingsocial.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface MarketplaceTransactionRepository extends JpaRepository<MarketplaceTransaction, Long> {
    Page<MarketplaceTransaction> findByBuyerOrderByCreatedAtDesc(User buyer, Pageable pageable);
    Page<MarketplaceTransaction> findBySellerOrderByCreatedAtDesc(User seller, Pageable pageable);
    Optional<MarketplaceTransaction> findByListing(MarketplaceListing listing);
}
