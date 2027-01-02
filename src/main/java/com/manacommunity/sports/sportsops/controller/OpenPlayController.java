package com.manacommunity.sports.sportsops.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.sports.sportsops.entity.OpenPlayParticipant;
import com.manacommunity.sports.sportsops.entity.OpenPlaySession;
import com.manacommunity.sports.sportsops.service.OpenPlayService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sports-ops/open-play")
@RequiredArgsConstructor
public class OpenPlayController {
    private final OpenPlayService service;

    @GetMapping
    public List<OpenPlaySession> listOpen(@AuthenticationPrincipal UserPrincipal principal) {
        return service.listOpen(principal.getCommunityId());
    }

    @GetMapping("/discover")
    public List<OpenPlaySession> discoverOpen(
            @RequestParam(required = false) String sport,
            @RequestParam(required = false) String skillLevel) {
        return service.listPublicOpen(sport, skillLevel);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','SPORTS_ADMIN','COMMUNITY_ADMIN')")
    public List<OpenPlaySession> listAll(@AuthenticationPrincipal UserPrincipal principal) {
        return service.listAll(principal.getCommunityId());
    }

    @PostMapping
    public OpenPlaySession create(@AuthenticationPrincipal UserPrincipal principal,
                                  @RequestBody OpenPlaySession session) {
        session.setCommunityId(principal.getCommunityId());
        session.setOrganizerId(principal.getUserId());
        return service.create(session);
    }

    @PostMapping("/{sessionId}/join")
    public OpenPlayParticipant join(@AuthenticationPrincipal UserPrincipal principal,
                                    @PathVariable Long sessionId) {
        return service.join(principal.getCommunityId(), sessionId, principal.getUserId());
    }

    @PostMapping("/{sessionId}/waitlist")
    public OpenPlayParticipant joinWaitlist(@AuthenticationPrincipal UserPrincipal principal,
                                            @PathVariable Long sessionId) {
        return service.joinWaitlist(principal.getCommunityId(), sessionId, principal.getUserId());
    }

    public record ConfirmPaymentRequest(Long paymentOrderId) {}

    @PostMapping("/{sessionId}/confirm-payment")
    public OpenPlayParticipant confirmPayment(@AuthenticationPrincipal UserPrincipal principal,
                                              @PathVariable Long sessionId,
                                              @RequestBody ConfirmPaymentRequest body) {
        return service.confirmPayment(sessionId, principal.getUserId(), body != null ? body.paymentOrderId() : null);
    }

    @PostMapping("/{sessionId}/release-expired-holds")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','SPORTS_ADMIN','COMMUNITY_ADMIN')")
    public Map<String, Object> releaseExpiredHolds(@PathVariable Long sessionId) {
        int released = service.releaseExpiredHolds(sessionId);
        return Map.of("releasedHolds", released);
    }

    @DeleteMapping("/{sessionId}/leave")
    public Map<String, Object> leave(@AuthenticationPrincipal UserPrincipal principal,
                                     @PathVariable Long sessionId) {
        OpenPlayParticipant promoted = service.leaveAndPromote(sessionId, principal.getUserId());
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("status", "CANCELLED");
        if (promoted != null) {
            res.put("promotedUserId", promoted.getUserId());
            res.put("promotedStatus", promoted.getStatus());
        }
        return res;
    }

    @PutMapping("/{sessionId}/close")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','SPORTS_ADMIN','COMMUNITY_ADMIN')")
    public OpenPlaySession close(@AuthenticationPrincipal UserPrincipal principal,
                                 @PathVariable Long sessionId) {
        return service.close(principal.getCommunityId(), sessionId);
    }

    @GetMapping("/{sessionId}/participants")
    public List<OpenPlayParticipant> participants(@AuthenticationPrincipal UserPrincipal principal,
                                                @PathVariable Long sessionId) {
        if (principal != null && principal.getCommunityId() != null) {
            return service.participants(principal.getCommunityId(), sessionId);
        }
        return service.participants(sessionId);
    }
}
