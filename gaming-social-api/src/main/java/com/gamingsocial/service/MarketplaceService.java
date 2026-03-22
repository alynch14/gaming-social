package com.gamingsocial.service;

import com.gamingsocial.dto.request.MarketplaceListingRequest;
import com.gamingsocial.dto.request.PurchaseRequest;
import com.gamingsocial.dto.response.MarketplaceListingResponse;
import com.gamingsocial.dto.response.MarketplaceTransactionResponse;
import com.gamingsocial.dto.response.PagedResponse;
import com.gamingsocial.exception.BadRequestException;
import com.gamingsocial.exception.ResourceNotFoundException;
import com.gamingsocial.exception.UnauthorizedException;
import com.gamingsocial.model.*;
import com.gamingsocial.model.enums.ListingStatus;
import com.gamingsocial.model.enums.NotificationType;
import com.gamingsocial.model.enums.TransactionStatus;
import com.gamingsocial.repository.MarketplaceListingRepository;
import com.gamingsocial.repository.MarketplaceTransactionRepository;
import com.gamingsocial.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MarketplaceService {

    private final MarketplaceListingRepository listingRepository;
    private final MarketplaceTransactionRepository transactionRepository;
    private final SecurityUtils securityUtils;
    private final UserService userService;
    private final UserGameService userGameService;
    private final GameService gameService;
    private final NotificationService notificationService;

    @Transactional
    public MarketplaceListingResponse createListing(MarketplaceListingRequest request) {
        User seller = securityUtils.getCurrentUser();
        UserGame userGame = userGameService.findById(request.getUserGameId());
        if (!userGame.getUser().getId().equals(seller.getId())) throw new UnauthorizedException("Not your game");

        MarketplaceListing listing = MarketplaceListing.builder()
            .seller(seller).userGame(userGame).title(request.getTitle())
            .description(request.getDescription()).price(request.getPrice())
            .condition(request.getCondition()).imageUrl(request.getImageUrl()).build();

        return toListingResponse(listingRepository.save(listing));
    }

    public PagedResponse<MarketplaceListingResponse> getActiveListings(Pageable pageable) {
        return PagedResponse.from(
            listingRepository.findByStatusOrderByCreatedAtDesc(ListingStatus.ACTIVE, pageable)
                .map(this::toListingResponse));
    }

    public PagedResponse<MarketplaceListingResponse> searchListings(String query, Pageable pageable) {
        return PagedResponse.from(listingRepository.searchActive(query, pageable).map(this::toListingResponse));
    }

    public PagedResponse<MarketplaceListingResponse> searchByGame(String gameTitle, Pageable pageable) {
        return PagedResponse.from(listingRepository.findActiveByGameTitle(gameTitle, pageable).map(this::toListingResponse));
    }

    public MarketplaceListingResponse getListing(Long id) {
        return toListingResponse(findListingById(id));
    }

    public PagedResponse<MarketplaceListingResponse> getMyListings(Pageable pageable) {
        User user = securityUtils.getCurrentUser();
        return PagedResponse.from(listingRepository.findBySellerOrderByCreatedAtDesc(user, pageable).map(this::toListingResponse));
    }

    @Transactional
    public void cancelListing(Long listingId) {
        User user = securityUtils.getCurrentUser();
        MarketplaceListing listing = findListingById(listingId);
        if (!listing.getSeller().getId().equals(user.getId())) throw new UnauthorizedException("Not your listing");
        if (listing.getStatus() != ListingStatus.ACTIVE) throw new BadRequestException("Listing is not active");
        listing.setStatus(ListingStatus.CANCELLED);
        listingRepository.save(listing);
    }

    @Transactional
    public MarketplaceTransactionResponse purchase(Long listingId, PurchaseRequest request) {
        User buyer = securityUtils.getCurrentUser();
        MarketplaceListing listing = findListingById(listingId);

        if (listing.getStatus() != ListingStatus.ACTIVE) throw new BadRequestException("Listing is not available");
        if (listing.getSeller().getId().equals(buyer.getId())) throw new BadRequestException("Cannot buy your own listing");

        listing.setStatus(ListingStatus.SOLD);
        listingRepository.save(listing);

        MarketplaceTransaction tx = MarketplaceTransaction.builder()
            .listing(listing).buyer(buyer).seller(listing.getSeller())
            .finalPrice(listing.getPrice()).buyerMessage(request.getBuyerMessage())
            .transactionStatus(TransactionStatus.COMPLETED)
            .completedAt(LocalDateTime.now()).build();
        tx = transactionRepository.save(tx);

        notificationService.createNotification(listing.getSeller(), buyer, NotificationType.MARKETPLACE_SOLD,
            buyer.getUsername() + " purchased \"" + listing.getTitle() + "\"", listingId, "LISTING");
        notificationService.createNotification(buyer, listing.getSeller(), NotificationType.MARKETPLACE_PURCHASED,
            "You purchased \"" + listing.getTitle() + "\"", listingId, "LISTING");

        return toTransactionResponse(tx);
    }

    public PagedResponse<MarketplaceTransactionResponse> getPurchases(Pageable pageable) {
        User user = securityUtils.getCurrentUser();
        return PagedResponse.from(transactionRepository.findByBuyerOrderByCreatedAtDesc(user, pageable).map(this::toTransactionResponse));
    }

    public PagedResponse<MarketplaceTransactionResponse> getSales(Pageable pageable) {
        User user = securityUtils.getCurrentUser();
        return PagedResponse.from(transactionRepository.findBySellerOrderByCreatedAtDesc(user, pageable).map(this::toTransactionResponse));
    }

    private MarketplaceListing findListingById(Long id) {
        return listingRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Listing", id));
    }

    private MarketplaceListingResponse toListingResponse(MarketplaceListing ml) {
        return MarketplaceListingResponse.builder()
            .id(ml.getId()).seller(userService.toSummary(ml.getSeller()))
            .game(gameService.toSummary(ml.getUserGame().getGame()))
            .title(ml.getTitle()).description(ml.getDescription()).price(ml.getPrice())
            .condition(ml.getCondition().name()).status(ml.getStatus().name())
            .imageUrl(ml.getImageUrl()).createdAt(ml.getCreatedAt()).updatedAt(ml.getUpdatedAt()).build();
    }

    private MarketplaceTransactionResponse toTransactionResponse(MarketplaceTransaction tx) {
        return MarketplaceTransactionResponse.builder()
            .id(tx.getId()).listing(toListingResponse(tx.getListing()))
            .buyer(userService.toSummary(tx.getBuyer())).seller(userService.toSummary(tx.getSeller()))
            .finalPrice(tx.getFinalPrice()).transactionStatus(tx.getTransactionStatus().name())
            .buyerMessage(tx.getBuyerMessage()).createdAt(tx.getCreatedAt()).completedAt(tx.getCompletedAt()).build();
    }
}
