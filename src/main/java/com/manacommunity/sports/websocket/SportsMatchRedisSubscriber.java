package com.manacommunity.sports.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Forwards live match scoring events received from {@value SportsWebSocketRedisConfig#MATCH_EVENTS_CHANNEL}
 * to local STOMP subscribers using the same topic layout as core-service.
 */
@Slf4j
@Component
public class SportsMatchRedisSubscriber implements MessageListener {

    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper;

    public SportsMatchRedisSubscriber(
            @Autowired(required = false) SimpMessagingTemplate messagingTemplate,
            ObjectMapper objectMapper) {
        this.messagingTemplate = messagingTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            String json = new String(message.getBody(), StandardCharsets.UTF_8);
            JsonNode root = objectMapper.readTree(json);
            if (!root.has("matchId")) {
                log.warn("Discarding malformed sports match Redis event: {}", json);
                return;
            }
            if (messagingTemplate == null) {
                return;
            }

            Long matchId = root.get("matchId").asLong();
            messagingTemplate.convertAndSend("/topic/matches/" + matchId + "/live", root);

            if (root.has("lastBall") && !root.get("lastBall").isNull()) {
                messagingTemplate.convertAndSend("/topic/match/" + matchId, root.get("lastBall"));
            }

            messagingTemplate.convertAndSend("/topic/match/" + matchId + "/state", root);

            if (root.has("scoringConfig") || root.has("periods") || root.has("scoreTeamA")) {
                messagingTemplate.convertAndSend("/topic/match/" + matchId + "/generic-state", root);
            }

            log.debug("Forwarded Redis sports match event for matchId={} to STOMP subscribers", matchId);
        } catch (Exception e) {
            log.error("Failed to process Redis sports match event", e);
        }
    }
}
