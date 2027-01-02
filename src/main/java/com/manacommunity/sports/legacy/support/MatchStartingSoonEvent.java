package com.manacommunity.sports.legacy.support;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.List;

@Getter
public class MatchStartingSoonEvent extends ApplicationEvent {

    private final Long matchId;
    private final String matchTitle;
    private final String sport;
    private final String venue;
    private final String scheduledAt;
    private final List<Long> allPlayerIds;
    private final Long communityId;

    public MatchStartingSoonEvent(Object source,
                                  Long matchId,
                                  String matchTitle,
                                  String sport,
                                  String venue,
                                  String scheduledAt,
                                  List<Long> allPlayerIds,
                                  Long communityId) {
        super(source);
        this.matchId = matchId;
        this.matchTitle = matchTitle;
        this.sport = sport;
        this.venue = venue;
        this.scheduledAt = scheduledAt;
        this.allPlayerIds = allPlayerIds != null ? allPlayerIds : List.of();
        this.communityId = communityId;
    }
}
