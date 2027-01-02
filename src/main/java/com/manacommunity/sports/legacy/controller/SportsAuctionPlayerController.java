package com.manacommunity.sports.legacy.controller;

import com.manacommunity.sports.legacy.dto.SportsAuctionPlayerRequest;
import com.manacommunity.sports.legacy.dto.SportsAuctionPlayerResponse;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.sports.legacy.model.SportsAuctionPlayer;
import com.manacommunity.sports.legacy.model.SportsAuctionConfig;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.sports.legacy.service.SportsAuctionPlayerService;
import com.manacommunity.sports.legacy.service.SportsAuctionService;
import com.manacommunity.sports.user.service.LoggedInUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auction/players")
@RequiredArgsConstructor
public class SportsAuctionPlayerController {

    private final SportsAuctionPlayerService auctionPlayerService;
    private final SportsAuctionService auctionService;
    private final LoggedInUserService loggedInUserService;

    @DeleteMapping("/{playerId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','AUCTION_ADMIN','SPORTS_ADMIN','COMMUNITY_ADMIN')")
    public ResponseEntity<Void> deletePlayer(
            @PathVariable Long playerId,
            @AuthenticationPrincipal UserPrincipal principal) {
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requirePlayerAccess(playerId, loggedInUser);
        auctionService.deletePlayer(playerId);
        return ResponseEntity.noContent().build();
    }

    public static SportsAuctionPlayerResponse toResponse(SportsAuctionPlayer p) {
        return toResponse(p, com.manacommunity.sports.legacy.util.AuctionPlayerPhoto.urlFor(p.getUser(), p.getPlayerName()));
    }

    public static SportsAuctionPlayerResponse toResponse(SportsAuctionPlayer p, String resolvedProfilePicUrl) {
        return SportsAuctionPlayerResponse.builder()
                .id(p.getId())
                .configId(p.getConfig() != null ? p.getConfig().getId() : null)
                .userId(p.getUser() != null ? p.getUser().getId() : null)
                .playerName(p.getPlayerName())
                .category(p.getCategory())
                .playerRole(p.getPlayerRole())
                .age(p.getAge())
                .basePrice(p.getBasePrice())
                .statsJson(p.getStatsJson())
                .queueOrder(p.getQueueOrder())
                .status(p.getStatus() != null ? p.getStatus().name() : null)
                .assignedTeamId(p.getAssignedTeam() != null ? p.getAssignedTeam().getId() : null)
                .assignedTeamName(p.getAssignedTeam() != null ? p.getAssignedTeam().getTeamName() : null)
                .soldPrice(p.getSoldPrice())
                .rtmUsed(p.getRtmUsed())
                .soldAt(p.getSoldAt())
                .innings(p.getInnings())
                .bestBowling(p.getBestBowling())
                .cricHeroesId(p.getCricheroesId())
                .cricHeroesUrl(p.getCricheroesUrl())
                .verifiedAt(p.getVerifiedAt())
                .profilePicUrl(resolvedProfilePicUrl)
                .flatNumber(com.manacommunity.sports.legacy.util.AuctionPlayerFlat.labelFor(p.getUser()))
                .build();
    }
}
