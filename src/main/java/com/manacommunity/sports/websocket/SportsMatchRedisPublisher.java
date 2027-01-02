package com.manacommunity.sports.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import static com.manacommunity.sports.websocket.SportsWebSocketRedisConfig.MATCH_EVENTS_CHANNEL;

/**
 * Publishes live match state events via Redis Pub/Sub when enabled, falling back to local
 * STOMP topic delivery ({@code /topic/matches/{matchId}/live}, {@code /topic/match/{matchId}/state},
 * and {@code /topic/match/{matchId}} when a ball event is supplied).
 */
@Slf4j
@Component
public class SportsMatchRedisPublisher {

    private final StringRedisTemplate redisTemplate;
    private final SimpMessagingTemplate localMessagingTemplate;
    private final ObjectMapper objectMapper;
    private final boolean redisPubSubEnabled;

    @Autowired
    public SportsMatchRedisPublisher(
            @Autowired(required = false) StringRedisTemplate redisTemplate,
            @Autowired(required = false) SimpMessagingTemplate localMessagingTemplate,
            ObjectMapper objectMapper,
            @Value("${app.websocket.redis.enabled:false}") boolean redisPubSubEnabled) {
        this.redisTemplate = redisTemplate;
        this.localMessagingTemplate = localMessagingTemplate;
        this.objectMapper = objectMapper;
        this.redisPubSubEnabled = redisPubSubEnabled;
    }

    public void publishEvent(Object eventPayload, Long matchId) {
        publishEvent(eventPayload, matchId, null);
    }

    public void publishSerializedStrict(String json, Long matchId) {
        if (matchId == null || json == null) {
            return;
        }
        if (redisPubSubEnabled && redisTemplate != null) {
            redisTemplate.convertAndSend(MATCH_EVENTS_CHANNEL, json);
            return;
        }
        if (localMessagingTemplate != null) {
            localMessagingTemplate.convertAndSend("/topic/match/" + matchId + "/state", json);
            localMessagingTemplate.convertAndSend("/topic/matches/" + matchId + "/live", json);
        }
    }

    public void publishEvent(Object eventPayload, Long matchId, Object lastBall) {
        if (matchId == null) {
            return;
        }
        if (redisPubSubEnabled && redisTemplate != null) {
            try {
                String json = serializeWithLastBall(eventPayload, lastBall);
                redisTemplate.convertAndSend(MATCH_EVENTS_CHANNEL, json);
                log.debug("Published match event to Redis channel {}: matchId={}", MATCH_EVENTS_CHANNEL, matchId);
                return;
            } catch (Exception e) {
                log.warn("Redis publish failed, falling back to local STOMP broadcast for matchId={}: {}",
                        matchId, e.getMessage());
            }
        }

        if (localMessagingTemplate != null) {
            if (lastBall != null) {
                localMessagingTemplate.convertAndSend("/topic/match/" + matchId, lastBall);
            }
            localMessagingTemplate.convertAndSend("/topic/match/" + matchId + "/state", eventPayload);
            localMessagingTemplate.convertAndSend("/topic/matches/" + matchId + "/live", eventPayload);
        }
    }

    private String serializeWithLastBall(Object eventPayload, Object lastBall) throws Exception {
        if (lastBall == null) {
            return objectMapper.writeValueAsString(eventPayload);
        }
        JsonNode root = objectMapper.valueToTree(eventPayload);
        if (root instanceof ObjectNode obj) {
            obj.set("lastBall", objectMapper.valueToTree(lastBall));
            return objectMapper.writeValueAsString(obj);
        }
        return objectMapper.writeValueAsString(eventPayload);
    }
}
