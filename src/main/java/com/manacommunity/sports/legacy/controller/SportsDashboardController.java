package com.manacommunity.sports.legacy.controller;
import com.manacommunity.sports.legacy.dto.SportsDashboardResponse.*;

import com.manacommunity.common.dto.NotificationResponse;
import com.manacommunity.sports.legacy.dto.SportsDashboardResponse;
import com.manacommunity.sports.service.NotificationManagementService;
import com.manacommunity.sports.service.PermissionCheckService;
import com.manacommunity.sports.legacy.service.SportsDashboardService;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.sports.user.service.LoggedInUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.manacommunity.sports.constants.PermissionConstants.VIEW_SPORTS_MAIN;
import static com.manacommunity.sports.constants.PermissionConstants.VIEW_SPORTS_MENU;

@RestController("legacySportsDashboardController")
@RequestMapping("/api/sports/dashboard")
@RequiredArgsConstructor
public class SportsDashboardController {

    private final SportsDashboardService dashboardService;
    private final LoggedInUserService loggedInUserService;
    private final PermissionCheckService permissionCheckService;
    private final NotificationManagementService notificationService;

    @GetMapping("/all")
    public ResponseEntity<SportsDashboardResponse> getAll(
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, VIEW_SPORTS_MAIN, VIEW_SPORTS_MENU);
        AppUser user = loggedInUserService.resolve(principal);
        return ResponseEntity.ok(dashboardService.getAll(user));
    }

    @GetMapping("/upcoming-events")
    public ResponseEntity<List<UpcomingEvent>> getUpcomingEvents(
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, VIEW_SPORTS_MAIN);
        AppUser user = loggedInUserService.resolve(principal);
        return ResponseEntity.ok(dashboardService.getUpcomingEvents(user));
    }

    @GetMapping("/completed-tournaments")
    public ResponseEntity<List<TournamentCard>> getCompletedTournaments(
            @AuthenticationPrincipal UserPrincipal principal) {
        permissionCheckService.requireAnyPermission(principal, VIEW_SPORTS_MAIN);
        AppUser user = loggedInUserService.resolve(principal);
        return ResponseEntity.ok(dashboardService.getCompletedTournaments(user));
    }
}
