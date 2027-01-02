package com.manacommunity.sports.unit.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.manacommunity.sports.controller.scheduler.LiveScoringController;
import com.manacommunity.sports.dto.AuctionBidResponse;
import com.manacommunity.sports.dto.scheduler.BallEventRequest;
import com.manacommunity.sports.dto.scheduler.BallEventResponse;
import com.manacommunity.sports.dto.scheduler.LiveMatchStateResponse;
import com.manacommunity.sports.service.AuctionWebSocketService;
import com.manacommunity.sports.service.scheduler.LiveScoringService;
import com.manacommunity.sports.websocket.SportsAuctionRedisPublisher;
import com.manacommunity.sports.websocket.SportsAuctionRedisSubscriber;
import com.manacommunity.sports.websocket.SportsMatchRedisPublisher;
import com.manacommunity.sports.websocket.SportsMatchRedisSubscriber;
import com.manacommunity.sports.websocket.SportsWebSocketRedisConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.connection.DefaultMessage;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WebSocketBroadcastParityTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock private SimpMessagingTemplate messagingTemplate;
    @Mock private LiveScoringService liveScoringService;
    @Mock private StringRedisTemplate redisTemplate;

    @Test
    void auctionBroadcast_publishesToBothLegacyAndSportsAuctionTopics() {
        AuctionWebSocketService service = new AuctionWebSocketService(messagingTemplate);
        AuctionBidResponse bid = mock(AuctionBidResponse.class);

        service.broadcastBid(42L, bid);

        verify(messagingTemplate).convertAndSend(eq("/topic/auction/42"), any(AuctionWebSocketService.AuctionEvent.class));
        verify(messagingTemplate).convertAndSend(eq("/topic/sports-auction/42"), any(AuctionWebSocketService.AuctionEvent.class));
    }

    @Test
    void liveScoringRecordBall_publishesToBothStateAndMatchesLiveTopics() {
        LiveScoringController controller = new LiveScoringController(liveScoringService, messagingTemplate);
        BallEventRequest req = mock(BallEventRequest.class);
        BallEventResponse ballResp = mock(BallEventResponse.class);
        LiveMatchStateResponse state = mock(LiveMatchStateResponse.class);

        when(liveScoringService.recordBall(req, null)).thenReturn(ballResp);
        when(liveScoringService.getMatchState(77L)).thenReturn(state);

        controller.recordBallRest(77L, req);

        verify(messagingTemplate).convertAndSend("/topic/match/77", ballResp);
        verify(messagingTemplate).convertAndSend("/topic/match/77/state", state);
        verify(messagingTemplate).convertAndSend("/topic/matches/77/live", state);
    }

    @Test
    void auctionRedisPublisher_usesRedisChannelWhenEnabledAndFallsBackLocallyOnDisabled() {
        SportsAuctionRedisPublisher enabledPublisher =
                new SportsAuctionRedisPublisher(redisTemplate, messagingTemplate, objectMapper, true);
        enabledPublisher.publishEvent(42L, Map.of("type", "BID_PLACED"));

        verify(redisTemplate).convertAndSend(eq(SportsWebSocketRedisConfig.AUCTION_EVENTS_CHANNEL), contains("\"configId\":42"));
        verify(messagingTemplate, never()).convertAndSend(anyString(), any(Object.class));

        SportsAuctionRedisPublisher disabledPublisher =
                new SportsAuctionRedisPublisher(redisTemplate, messagingTemplate, objectMapper, false);
        Map<String, String> payload = Map.of("type", "PLAYER_SOLD");
        disabledPublisher.publishEvent(42L, payload);

        verify(messagingTemplate).convertAndSend("/topic/sports-auction/42", payload);
        verify(messagingTemplate).convertAndSend("/topic/auction/42", payload);
    }

    @Test
    void matchRedisPublisher_usesRedisChannelWhenEnabledAndFallsBackLocallyOnDisabled() {
        SportsMatchRedisPublisher enabledPublisher =
                new SportsMatchRedisPublisher(redisTemplate, messagingTemplate, objectMapper, true);
        enabledPublisher.publishEvent(Map.of("matchId", 77L, "status", "LIVE"), 77L, Map.of("runs", 4));

        verify(redisTemplate).convertAndSend(eq(SportsWebSocketRedisConfig.MATCH_EVENTS_CHANNEL), contains("\"lastBall\""));
        verify(messagingTemplate, never()).convertAndSend(anyString(), any(Object.class));

        SportsMatchRedisPublisher disabledPublisher =
                new SportsMatchRedisPublisher(redisTemplate, messagingTemplate, objectMapper, false);
        Map<String, Object> payload = Map.of("matchId", 77L, "status", "LIVE");
        Map<String, Object> ball = Map.of("runs", 6);
        disabledPublisher.publishEvent(payload, 77L, ball);

        verify(messagingTemplate).convertAndSend("/topic/match/77", ball);
        verify(messagingTemplate).convertAndSend("/topic/match/77/state", payload);
        verify(messagingTemplate).convertAndSend("/topic/matches/77/live", payload);
    }

    @Test
    void redisSubscribers_forwardAuctionAndMatchEventsToAllCompatibleStompTopics() {
        SportsAuctionRedisSubscriber auctionSubscriber = new SportsAuctionRedisSubscriber(messagingTemplate, objectMapper);
        byte[] auctionBytes = "{\"configId\":99,\"payload\":{\"type\":\"BID_PLACED\"}}".getBytes(StandardCharsets.UTF_8);
        auctionSubscriber.onMessage(
                new DefaultMessage(SportsWebSocketRedisConfig.AUCTION_EVENTS_CHANNEL.getBytes(StandardCharsets.UTF_8), auctionBytes),
                null);

        verify(messagingTemplate).convertAndSend(eq("/topic/sports-auction/99"), any(JsonNode.class));
        verify(messagingTemplate).convertAndSend(eq("/topic/auction/99"), any(JsonNode.class));

        SportsMatchRedisSubscriber matchSubscriber = new SportsMatchRedisSubscriber(messagingTemplate, objectMapper);
        byte[] matchBytes = "{\"matchId\":88,\"status\":\"LIVE\",\"lastBall\":{\"runs\":4}}".getBytes(StandardCharsets.UTF_8);
        matchSubscriber.onMessage(
                new DefaultMessage(SportsWebSocketRedisConfig.MATCH_EVENTS_CHANNEL.getBytes(StandardCharsets.UTF_8), matchBytes),
                null);

        verify(messagingTemplate).convertAndSend(eq("/topic/matches/88/live"), any(JsonNode.class));
        verify(messagingTemplate).convertAndSend(eq("/topic/match/88"), any(JsonNode.class));
        verify(messagingTemplate).convertAndSend(eq("/topic/match/88/state"), any(JsonNode.class));
    }
}
