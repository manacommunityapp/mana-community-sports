package com.manacommunity.sports.legacy.support;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service("legacySportsExpoPushService")
public class ExpoPushService {
    public void sendToUser(Long userId, String title, String body, Map<String, Object> data, String channelId) {
        log.debug("ExpoPush noop user={} title={} channel={}", userId, title, channelId);
    }

    public void sendToUsers(List<Long> userIds, String title, String body, Map<String, Object> data, String channelId) {
        log.debug("ExpoPush noop users={} title={} channel={}", userIds != null ? userIds.size() : 0, title, channelId);
    }

    public void sendToCommunity(Long communityId, String title, String body, Map<String, Object> data, String channelId) {
        log.debug("ExpoPush noop community={} title={} channel={}", communityId, title, channelId);
    }
}
