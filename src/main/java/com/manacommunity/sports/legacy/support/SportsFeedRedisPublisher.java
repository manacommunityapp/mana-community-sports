package com.manacommunity.sports.legacy.support;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component("legacySportsFeedRedisPublisher")
public class SportsFeedRedisPublisher {

    public void publish(Long communityId, Object payload) {
        log.debug("SportsFeedRedisPublisher noop publish for community={}", communityId);
    }

    public void publishFeedUpdate(Long communityId, Object payload) {
        log.debug("SportsFeedRedisPublisher feed update for community={}", communityId);
    }

    public void publishFeedRefresh(Map<String, String> payload) {
        log.debug("SportsFeedRedisPublisher feed refresh noop payload={}", payload);
    }
}
