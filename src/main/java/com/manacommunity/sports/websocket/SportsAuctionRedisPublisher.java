package com.manacommunity.sports.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import static com.manacommunity.sports.websocket.SportsWebSocketRedisConfig.AUCTION_EVENTS_CHANNEL;

/**
 * Publishes sports auction events via Redis Pub/Sub when enabled, falling back to local
 * STOMP topic delivery ({@code /topic/sports-auction/{configId}} and {@code /topic/auction/{configId}}).
 */
@Slf4j
@Component
public class SportsAuctionRedisPublisher {

    private final StringRedisTemplate redisTemplate;
    private final SimpMessagingTemplate localMessagingTemplate;
    private final ObjectMapper objectMapper;
    private final boolean redisPubSubEnabled;

    @Autowired
    public SportsAuctionRedisPublisher(
            @Autowired(required = false) StringRedisTemplate redisTemplate,
            @Autowired(required = false) SimpMessagingTemplate localMessagingTemplate,
            ObjectMapper objectMapper,
            @Value("${app.websocket.redis.enabled:false}") boolean redisPubSubEnabled) {
        this.redisTemplate = redisTemplate;
        this.localMessagingTemplate = localMessagingTemplate;
        this.objectMapper = objectMapper;
        this.redisPubSubEnabled = redisPubSubEnabled;
    }

    public void publishEvent(Long configId, Object eventPayload) {
        if (configId == null) {
            return;
        }
        if (redisPubSubEnabled && redisTemplate != null) {
            try {
                SportsAuctionRedisMessage message = new SportsAuctionRedisMessage(configId, eventPayload);
                String json = objectMapper.writeValueAsString(message);
                redisTemplate.convertAndSend(AUCTION_EVENTS_CHANNEL, json);
                log.debug("Published auction event to Redis channel {}: configId={}", AUCTION_EVENTS_CHANNEL, configId);
                return;
            } catch (Exception e) {
                log.warn("Redis publish failed, falling back to local STOMP broadcast for auction configId={}: {}",
                        configId, e.getMessage());
            }
        }

        if (localMessagingTemplate != null) {
            localMessagingTemplate.convertAndSend("/topic/sports-auction/" + configId, eventPayload);
            localMessagingTemplate.convertAndSend("/topic/auction/" + configId, eventPayload);
        }
    }
}
