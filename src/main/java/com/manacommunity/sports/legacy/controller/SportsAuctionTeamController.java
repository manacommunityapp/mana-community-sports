package com.manacommunity.sports.legacy.controller;

import com.manacommunity.sports.legacy.dto.SportsAuctionTeamBrandingRequest;
import com.manacommunity.sports.legacy.dto.SportsAuctionTeamRequest;
import com.manacommunity.sports.legacy.dto.SportsAuctionTeamResponse;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.sports.legacy.model.SportsAuctionTeam;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.sports.legacy.service.SportsAuctionService;
import com.manacommunity.sports.legacy.service.SportsAuctionTeamService;
import com.manacommunity.sports.user.service.LoggedInUserService;
import com.manacommunity.sports.service.PermissionCheckService;
import com.manacommunity.sports.constants.PermissionConstants;
import static com.manacommunity.sports.constants.PermissionConstants.*;
import static com.manacommunity.sports.constants.PermissionConstants.*;
import static com.manacommunity.sports.constants.PermissionConstants.CREATE_EDIT_PLAYER_POOL;
import static com.manacommunity.sports.constants.PermissionConstants.CREATE_EDIT_TEAMS_DASHBOARD;
import static com.manacommunity.sports.constants.PermissionConstants.VIEW_PLAYER_POOL;
import static com.manacommunity.sports.constants.PermissionConstants.VIEW_TEAMS_DASHBOARD;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/auction/teams")
@RequiredArgsConstructor
public class SportsAuctionTeamController {

    private final SportsAuctionTeamService auctionTeamService;
    private final SportsAuctionService auctionService;
    private final LoggedInUserService loggedInUserService;
    private final PermissionCheckService permissionCheckService;
    private final com.manacommunity.sports.legacy.service.SportsAuctionTeamContactService teamContactService;

    /** Captain management: every team, including those waiting for a captain. */
    @GetMapping("/{configId}/all")
    public ResponseEntity<List<SportsAuctionTeamResponse>> getAllTeams(
            @PathVariable Long configId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_TEAMS_DASHBOARD);
        auctionService.requireConfigAccess(configId, loggedInUserService.resolve(principal));
        return ResponseEntity.ok(auctionService.getTeamResponses(configId, false));
    }

    @PutMapping("/{teamId}/captain")
    public ResponseEntity<SportsAuctionTeamResponse> assignCaptain(
            @PathVariable Long teamId,
            @RequestParam Long userId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_TEAMS_DASHBOARD);
        log.info("Assigning captain userId={} to teamId={}", userId, teamId);
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requireTeamAccess(teamId, loggedInUser);
        auctionService.requireCaptainCandidate(auctionTeamService.getTeamConfigId(teamId), userId);
        return ResponseEntity.ok(toResponse(auctionTeamService.assignCaptain(teamId, userId)));
    }

    @DeleteMapping("/{teamId}/captain")
    public ResponseEntity<SportsAuctionTeamResponse> withdrawCaptain(
            @PathVariable Long teamId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_TEAMS_DASHBOARD);
        log.info("Withdrawing captain of teamId={}", teamId);
        auctionService.requireTeamAccess(teamId, loggedInUserService.resolve(principal));
        return ResponseEntity.ok(toResponse(auctionTeamService.withdrawCaptain(teamId)));
    }

    /** Flats and phone numbers of a squad: organisers only. */
    @GetMapping("/{teamId}/contacts")
    public ResponseEntity<List<com.manacommunity.sports.legacy.dto.SportsAuctionTeamContactResponse>> getTeamContacts(
            @PathVariable Long teamId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal,
                CREATE_EDIT_TEAMS_DASHBOARD, CREATE_EDIT_AUCTION_RESULTS);
        auctionService.requireTeamAccess(teamId, loggedInUserService.resolve(principal));
        return ResponseEntity.ok(teamContactService.contacts(teamId));
    }

    @PutMapping("/{teamId}/branding")
    public ResponseEntity<SportsAuctionTeamResponse> updateBranding(
            @PathVariable Long teamId,
            @RequestBody SportsAuctionTeamBrandingRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_TEAMS_DASHBOARD, VIEW_TEAMS_DASHBOARD, VIEW_PLAYER_POOL);
        AppUser loggedInUser = loggedInUserService.resolve(principal);
        auctionService.requireTeamAccess(teamId, loggedInUser);
        boolean isAdmin = permissionCheckService.hasAnyPermission(principal, CREATE_EDIT_TEAMS_DASHBOARD);
        SportsAuctionTeam updated = auctionTeamService.updateTeamBranding(
                teamId,
                req != null ? req.logoUrl() : null,
                req != null ? req.logoEmoji() : null,
                req != null ? req.colorHex() : null,
                loggedInUser.getId(),
                isAdmin
        );
        return ResponseEntity.ok(toResponse(updated));
    }

    @DeleteMapping("/{teamId}/leave")
    public ResponseEntity<Void> leaveTeam(
            @PathVariable Long teamId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, VIEW_PLAYER_POOL);
        AppUser user = loggedInUserService.resolve(principal);
        auctionService.requireTeamAccess(teamId, user);
        auctionTeamService.leaveTeam(teamId, user.getId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{teamId}/dissolve")
    public ResponseEntity<Void> dissolveTeam(
            @PathVariable Long teamId,
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, CREATE_EDIT_TEAMS_DASHBOARD);
        AppUser user = loggedInUserService.resolve(principal);
        auctionService.requireTeamAccess(teamId, user);
        auctionTeamService.dissolveTeam(teamId, user.getId());
        return ResponseEntity.noContent().build();
    }

    private SportsAuctionTeamResponse toResponse(SportsAuctionTeam t) {
        return auctionService.toTeamResponse(t);
    }
}
