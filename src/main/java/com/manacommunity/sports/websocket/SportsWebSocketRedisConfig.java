package com.manacommunity.sports.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

import java.time.Duration;

/**
 * Configures distributed Redis Pub/Sub topics and listener container matching core-service
 * ({@code sports:match:events} and {@code sports:auction:events}) when Redis Pub/Sub is enabled.
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "app.websocket.redis.enabled", havingValue = "true")
public class SportsWebSocketRedisConfig {

    public static final String MATCH_EVENTS_CHANNEL = "sports:match:events";
    public static final String AUCTION_EVENTS_CHANNEL = "sports:auction:events";

    @Bean
    public ChannelTopic sportsMatchEventsTopic() {
        return new ChannelTopic(MATCH_EVENTS_CHANNEL);
    }

    @Bean
    public ChannelTopic sportsAuctionEventsTopic() {
        return new ChannelTopic(AUCTION_EVENTS_CHANNEL);
    }

    @Bean
    public RedisMessageListenerContainer sportsRedisMessageListenerContainer(
            @Autowired(required = false) RedisConnectionFactory connectionFactory,
            SportsMatchRedisSubscriber matchSubscriber,
            SportsAuctionRedisSubscriber auctionSubscriber,
            ChannelTopic sportsMatchEventsTopic,
            ChannelTopic sportsAuctionEventsTopic) {

        if (connectionFactory == null) {
            log.warn("RedisConnectionFactory unavailable — Redis Pub/Sub disabled; using local STOMP broker only.");
            return null;
        }

        RedisMessageListenerContainer container =
                new PatientRedisListenerContainer(Duration.ofSeconds(60), Duration.ofSeconds(2));
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(matchSubscriber, sportsMatchEventsTopic);
        container.addMessageListener(auctionSubscriber, sportsAuctionEventsTopic);

        log.info("Initialized sports RedisMessageListenerContainer for channels: {}, {}",
                MATCH_EVENTS_CHANNEL, AUCTION_EVENTS_CHANNEL);
        return container;
    }
}
