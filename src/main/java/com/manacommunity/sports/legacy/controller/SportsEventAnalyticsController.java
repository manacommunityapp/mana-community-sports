package com.manacommunity.sports.legacy.controller;

import com.manacommunity.sports.legacy.dto.SportsAnalyticsResponse;
import com.manacommunity.sports.legacy.service.SportsAnalyticsService;
import com.manacommunity.sports.service.PermissionCheckService;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.sports.user.service.LoggedInUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.manacommunity.sports.constants.PermissionConstants.VIEW_SPORTS_ANALYTICS;

/**
 * Event-scoped tournament progress endpoints derived from actual lifecycle,
 * stage, fixture and verified result data.
 */
@RestController
@RequestMapping("/api/sports/events/{eventId}")
@RequiredArgsConstructor
public class SportsEventAnalyticsController {

    private final SportsAnalyticsService analyticsService;
    private final LoggedInUserService loggedInUserService;
    private final PermissionCheckService permissionCheckService;

    @GetMapping("/tournament-progress")
    public ResponseEntity<SportsAnalyticsResponse.TournamentEventProgress> getTournamentProgress(
            @PathVariable Long eventId,
            @RequestParam(required = false) Long communityId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(loadProgress(eventId, communityId, principal));
    }

    @GetMapping("/stages")
    public ResponseEntity<List<SportsAnalyticsResponse.EventProgressStage>> getStages(
            @PathVariable Long eventId,
            @RequestParam(required = false) Long communityId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(loadProgress(eventId, communityId, principal).stages());
    }

    @GetMapping("/fixtures")
    public ResponseEntity<List<SportsAnalyticsResponse.EventProgressFixture>> getFixtures(
            @PathVariable Long eventId,
            @RequestParam(required = false) Long communityId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(loadProgress(eventId, communityId, principal).fixtures());
    }

    @GetMapping("/results")
    public ResponseEntity<List<SportsAnalyticsResponse.EventProgressFixture>> getResults(
            @PathVariable Long eventId,
            @RequestParam(required = false) Long communityId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(loadProgress(eventId, communityId, principal).results());
    }

    @GetMapping("/teams")
    public ResponseEntity<List<SportsAnalyticsResponse.EventProgressTeam>> getTeams(
            @PathVariable Long eventId,
            @RequestParam(required = false) Long communityId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(loadProgress(eventId, communityId, principal).teams());
    }

    @GetMapping("/standings")
    public ResponseEntity<List<SportsAnalyticsResponse.EventProgressStandingGroup>> getStandings(
            @PathVariable Long eventId,
            @RequestParam(required = false) Long communityId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(loadProgress(eventId, communityId, principal).standings());
    }

    @GetMapping("/timeline")
    public ResponseEntity<List<SportsAnalyticsResponse.EventProgressTimelineItem>> getTimeline(
            @PathVariable Long eventId,
            @RequestParam(required = false) Long communityId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(loadProgress(eventId, communityId, principal).timeline());
    }

    private SportsAnalyticsResponse.TournamentEventProgress loadProgress(
            Long eventId, Long communityId, UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, VIEW_SPORTS_ANALYTICS);
        AppUser user = loggedInUserService.resolve(principal);
        return analyticsService.getEventTournamentProgress(user, communityId, eventId);
    }
}
