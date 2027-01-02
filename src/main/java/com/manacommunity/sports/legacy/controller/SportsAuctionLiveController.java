package com.manacommunity.sports.legacy.controller;
import com.manacommunity.sports.dto.BidRequest;
import com.manacommunity.sports.legacy.dto.PlayerWithBidResponse;
import com.manacommunity.sports.legacy.dto.AssignPlayerRequest;
import com.manacommunity.sports.legacy.dto.EditLastBidRequest;
import com.manacommunity.sports.legacy.dto.SoldPlayerRequest;
import com.manacommunity.sports.legacy.dto.UpdateSoldPlayerRequest;
import com.manacommunity.sports.legacy.dto.SportsAuctionBidResponse;
import com.manacommunity.sports.legacy.dto.SportsAuctionPlayerResponse;
import com.manacommunity.sports.legacy.dto.SportsAuctionTeamResponse;
import com.manacommunity.sports.legacy.dto.SportsAuctionUndoResponse;


import com.manacommunity.common.dto.*;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.sports.legacy.model.SportsAuctionBid;
import com.manacommunity.sports.legacy.model.SportsAuctionPlayer;
import com.manacommunity.sports.legacy.model.SportsAuctionTeam;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.sports.legacy.service.SportsAuctionService;
import com.manacommunity.sports.legacy.service.SportsAuctionTeamService;
import com.manacommunity.sports.user.service.LoggedInUserService;
import com.manacommunity.sports.service.PermissionCheckService;
import static com.manacommunity.sports.constants.PermissionConstants.*;
import static com.manacommunity.sports.constants.PermissionConstants.*;
import static com.manacommunity.sports.constants.PermissionConstants.CREATE_EDIT_LIVE_AUCTION;
import static com.manacommunity.sports.constants.PermissionConstants.VIEW_LIVE_AUCTION;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/auction/live")
@RequiredArgsConstructor
public class SportsAuctionLiveController {

    private final SportsAuctionService auctionService;
    private final SportsAuctionTeamService auctionTeamService;
    private final LoggedInUserService loggedInUserService;
    private final PermissionCheckService permissionCheckService;

    @PutMapping("/bid/last")
    public ResponseEntity<SportsAuctionBidResponse> editLastBid(
            @Valid @RequestBody EditLastBidRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_LIVE_AUCTION);
        log.info("Editing last bid playerId={} teamId={} amount={}", req.playerId(), req.teamId(), req.bidAmount());
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requirePlayerAccess(req.playerId(), loggedInUser);
        return ResponseEntity.ok(toBidResponse(auctionService.editLastBid(req, loggedInUser.getId())));
    }

    @DeleteMapping("/{playerId}/last-bid")
    public ResponseEntity<PlayerWithBidResponse> deleteLastBid(
            @PathVariable Long playerId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_LIVE_AUCTION);
        log.info("Deleting last bid playerId={}", playerId);
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requirePlayerAccess(playerId, loggedInUser);
        return ResponseEntity.ok(auctionService.deleteLastBid(playerId, loggedInUser.getId()));
    }

    @PutMapping("/sold")
    public ResponseEntity<SportsAuctionPlayerResponse> updateSoldPlayer(
            @Valid @RequestBody UpdateSoldPlayerRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_LIVE_AUCTION);
        log.info("Updating sold player playerId={} teamId={} soldPrice={}", req.playerId(), req.teamId(), req.soldPrice());
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requirePlayerAccess(req.playerId(), loggedInUser);
        SportsAuctionPlayer player = auctionService.updateSoldPlayer(req, loggedInUser.getId());
        return ResponseEntity.ok(auctionService.toPlayerResponse(player));
    }

    @PostMapping("/sold/{playerId}/requeue")
    public ResponseEntity<SportsAuctionPlayerResponse> requeueSoldPlayer(
            @PathVariable Long playerId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_LIVE_AUCTION);
        log.info("Requeueing sold player playerId={}", playerId);
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requirePlayerAccess(playerId, loggedInUser);
        SportsAuctionPlayer player = auctionService.requeueSoldPlayer(playerId, loggedInUser.getId());
        return ResponseEntity.ok(auctionService.toPlayerResponse(player));
    }

    @PostMapping("/assign")
    public ResponseEntity<SportsAuctionPlayerResponse> assignPlayer(
            @Valid @RequestBody AssignPlayerRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_LIVE_AUCTION);
        log.info("Assigning player playerId={} teamId={} amount={}", req.playerId(), req.teamId(), req.amount());
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requirePlayerAccess(req.playerId(), loggedInUser);
        SportsAuctionPlayer player = auctionService.assignPlayer(req, loggedInUser.getId());
        return ResponseEntity.ok(auctionService.toPlayerResponse(player));
    }

    @PostMapping("/{configId}/undo")
    public ResponseEntity<SportsAuctionUndoResponse> undoLastAction(
            @PathVariable Long configId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_LIVE_AUCTION);
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requireConfigAccess(configId, loggedInUser);
        return ResponseEntity.ok(auctionService.undoLastAction(configId, loggedInUser.getId()));
    }

    @GetMapping("/{configId}/history")
    public ResponseEntity<List<com.manacommunity.sports.legacy.dto.SportsAuctionActionResponse>> getActionHistory(
            @PathVariable Long configId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, VIEW_LIVE_AUCTION);
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requireConfigAccess(configId, loggedInUser);
        return ResponseEntity.ok(auctionService.getActionHistory(configId));
    }

    @PostMapping("/{configId}/requeue-unsold")
    public ResponseEntity<java.util.Map<String, Object>> requeueUnsold(
            @PathVariable Long configId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_LIVE_AUCTION);
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requireConfigAccess(configId, loggedInUser);
        int count = auctionService.requeueUnsoldPlayers(configId, loggedInUser.getId());
        return ResponseEntity.ok(java.util.Map.of("requeuedCount", count));
    }

    @GetMapping("/{configId}/reserve-pool")
    public ResponseEntity<List<SportsAuctionPlayerResponse>> getReservePool(
            @PathVariable Long configId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, VIEW_LIVE_AUCTION);
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requireConfigAccess(configId, loggedInUser);
        return ResponseEntity.ok(auctionService.getReservePool(configId));
    }

    @PostMapping("/{configId}/reset")
    public ResponseEntity<java.util.Map<String, Object>> resetAuction(
            @PathVariable Long configId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_LIVE_AUCTION);
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requireConfigAccess(configId, loggedInUser);
        return ResponseEntity.ok(auctionService.resetAuction(configId, loggedInUser.getId()));
    }

    @PostMapping("/{playerId}/withdraw")
    public ResponseEntity<SportsAuctionPlayerResponse> withdrawPlayer(
            @PathVariable Long playerId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_LIVE_AUCTION);
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requirePlayerAccess(playerId, loggedInUser);
        SportsAuctionPlayer player = auctionService.withdrawPlayer(playerId, loggedInUser.getId());
        return ResponseEntity.ok(auctionService.toPlayerResponse(player));
    }

    private SportsAuctionBidResponse toBidResponse(SportsAuctionBid b) {
        return SportsAuctionBidResponse.builder()
                .id(b.getId())
                .configId(b.getConfig() != null ? b.getConfig().getId() : null)
                .playerId(b.getPlayer() != null ? b.getPlayer().getId() : null)
                .teamId(b.getTeam() != null ? b.getTeam().getId() : null)
                .teamName(b.getTeam() != null ? b.getTeam().getTeamName() : null)
                .bidAmount(b.getBidAmount())
                .incrementUsed(b.getIncrementUsed())
                .isRtm(b.getIsRtm())
                .bidByUserId(b.getBidByUser() != null ? b.getBidByUser().getId() : null)
                .bidAt(b.getBidAt())
                .build();
    }
}
