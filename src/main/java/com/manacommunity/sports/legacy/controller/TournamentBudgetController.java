package com.manacommunity.sports.legacy.controller;

import com.manacommunity.sports.legacy.dto.TournamentBudgetRequest;
import com.manacommunity.sports.legacy.dto.TournamentBudgetResponse;
import com.manacommunity.sports.legacy.service.TournamentBudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.manacommunity.common.user.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/sports/budgets")
@RequiredArgsConstructor
public class TournamentBudgetController {

    private final TournamentBudgetService budgetService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','EVENT_ADMIN')")
    public ResponseEntity<List<TournamentBudgetResponse>> listByCommunity(@AuthenticationPrincipal UserPrincipal principal
) {
        Long communityId = principal.getCommunityId();
        return ResponseEntity.ok(budgetService.listByCommunity(communityId));
    }

    @GetMapping("/tournament/{tournamentId}")
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','EVENT_ADMIN')")
    public ResponseEntity<TournamentBudgetResponse> getByTournament(@PathVariable Long tournamentId) {
        return ResponseEntity.ok(budgetService.getByTournament(tournamentId));
    }

    @PutMapping("/tournament/{tournamentId}")
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','EVENT_ADMIN')")
    public ResponseEntity<TournamentBudgetResponse> createOrUpdate(
            @PathVariable Long tournamentId,
            @Valid @RequestBody TournamentBudgetRequest request) {
        return ResponseEntity.ok(budgetService.createOrUpdate(tournamentId, request));
    }

    @DeleteMapping("/tournament/{tournamentId}")
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long tournamentId) {
        budgetService.delete(tournamentId);
        return ResponseEntity.noContent().build();
    }
}
