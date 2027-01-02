package com.manacommunity.sports.controller.scheduler;

import com.manacommunity.common.enums.*;
import com.manacommunity.sports.dto.scheduler.BallEventRequest;
import com.manacommunity.sports.dto.scheduler.BallEventResponse;
import com.manacommunity.sports.dto.scheduler.LiveMatchStateResponse;
import com.manacommunity.sports.service.scheduler.LiveScoringService;
import com.manacommunity.sports.websocket.SportsMatchRedisPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
public class LiveScoringController {

    private final LiveScoringService liveScoringService;
    private final SimpMessagingTemplate messagingTemplate;
    private final SportsMatchRedisPublisher redisPublisher;

    public LiveScoringController(LiveScoringService liveScoringService, SimpMessagingTemplate messagingTemplate) {
        this(liveScoringService, messagingTemplate, null);
    }

    @Autowired
    public LiveScoringController(
            LiveScoringService liveScoringService,
            SimpMessagingTemplate messagingTemplate,
            @Autowired(required = false) SportsMatchRedisPublisher redisPublisher) {
        this.liveScoringService = liveScoringService;
        this.messagingTemplate = messagingTemplate;
        this.redisPublisher = redisPublisher;
    }

    @MessageMapping("/match/{matchId}/ball")
    public void handleBallEvent(@DestinationVariable Long matchId, BallEventRequest req, Principal principal) {
        if (principal == null) throw new org.springframework.security.access.AccessDeniedException("Authentication required");
        Long userId = Long.parseLong(principal.getName());
        BallEventResponse response = liveScoringService.recordBall(req, userId);
        broadcastBallAndState(matchId, response, liveScoringService.getMatchState(matchId));
    }

    @MessageMapping("/match/{matchId}/undo")
    public void handleUndo(@DestinationVariable Long matchId, java.util.Map<String, Integer> payload, Principal principal) {
        if (principal == null) throw new org.springframework.security.access.AccessDeniedException("Authentication required");
        Integer inningsNumber = payload.getOrDefault("inningsNumber", 1);
        BallEventResponse response = liveScoringService.undoLastBall(matchId, inningsNumber);
        messagingTemplate.convertAndSend("/topic/match/" + matchId + "/undo", response);

        broadcastState(matchId, liveScoringService.getMatchState(matchId));
    }

    @MessageMapping("/match/{matchId}/startInnings")
    public void handleStartInnings(@DestinationVariable Long matchId, java.util.Map<String, Integer> payload, Principal principal) {
        if (principal == null) throw new org.springframework.security.access.AccessDeniedException("Authentication required");
        Integer inningsNumber = payload.getOrDefault("inningsNumber", 1);
        liveScoringService.startInnings(matchId, inningsNumber);

        broadcastState(matchId, liveScoringService.getMatchState(matchId));
    }

    @GetMapping("/api/tournament/match/{matchId}/live")
    public LiveMatchStateResponse getLiveState(@PathVariable Long matchId) {
        return liveScoringService.getMatchState(matchId);
    }

    @PostMapping("/api/tournament/match/{matchId}/ball")
    @PreAuthorize("hasAnyRole('ADMIN','SPORTS_ADMIN','SPORTS_REFEREE','SUPER_ADMIN')")
    public BallEventResponse recordBallRest(@PathVariable Long matchId, @RequestBody BallEventRequest req) {
        BallEventResponse response = liveScoringService.recordBall(req, null);
        broadcastBallAndState(matchId, response, liveScoringService.getMatchState(matchId));
        return response;
    }

    @PostMapping("/api/tournament/match/{matchId}/undo")
    @PreAuthorize("hasAnyRole('ADMIN','SPORTS_ADMIN','SPORTS_REFEREE','SUPER_ADMIN')")
    public BallEventResponse undoBallRest(@PathVariable Long matchId, @RequestParam(defaultValue = "1") Integer inningsNumber) {
        BallEventResponse response = liveScoringService.undoLastBall(matchId, inningsNumber);
        messagingTemplate.convertAndSend("/topic/match/" + matchId + "/undo", response);
        broadcastState(matchId, liveScoringService.getMatchState(matchId));
        return response;
    }

    private void broadcastBallAndState(Long matchId, BallEventResponse ball, LiveMatchStateResponse state) {
        if (redisPublisher != null) {
            redisPublisher.publishEvent(state, matchId, ball);
            return;
        }
        messagingTemplate.convertAndSend("/topic/match/" + matchId, ball);
        broadcastState(matchId, state);
    }

    private void broadcastState(Long matchId, LiveMatchStateResponse state) {
        if (redisPublisher != null) {
            redisPublisher.publishEvent(state, matchId);
            return;
        }
        messagingTemplate.convertAndSend("/topic/match/" + matchId + "/state", state);
        messagingTemplate.convertAndSend("/topic/matches/" + matchId + "/live", state);
    }
}

