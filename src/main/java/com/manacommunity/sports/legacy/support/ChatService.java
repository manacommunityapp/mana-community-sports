package com.manacommunity.sports.legacy.support;

import com.manacommunity.common.model.Community;
import com.manacommunity.common.user.model.AppUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component("legacySportsChatService")
public class ChatService {
    public void ensureGroupForCommunity(Community community, AppUser owner, String groupName, List<Long> memberIds) {
        log.debug("Squad group sync noop for community={} group={} members={}",
                community != null ? community.getId() : null, groupName, memberIds != null ? memberIds.size() : 0);
    }
}
