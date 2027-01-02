package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

public record SportsGenericScoreResponse(
    Long id,
    Long matchId,
    Long teamId,
    String teamName,
    Long playerId,
    String playerName,
    String eventType,
    Integer periodNumber,
    Integer matchMinute,
    Integer pointsAwarded,
    String description,
    Long secondaryPlayerId,
    String secondaryPlayerName,
    String timestamp,
    Long matchVersion,
    Long scorerFencingToken
) {
    public SportsGenericScoreResponse(
        Long id,
        Long matchId,
        Long teamId,
        String teamName,
        Long playerId,
        String playerName,
        String eventType,
        Integer periodNumber,
        Integer matchMinute,
        Integer pointsAwarded,
        String description,
        Long secondaryPlayerId,
        String secondaryPlayerName,
        String timestamp
    ) {
        this(
            id, matchId, teamId, teamName, playerId, playerName, eventType,
            periodNumber, matchMinute, pointsAwarded, description,
            secondaryPlayerId, secondaryPlayerName, timestamp, null, null
        );
    }

    public SportsGenericScoreResponse withConcurrency(Long matchVersion, Long scorerFencingToken) {
        return new SportsGenericScoreResponse(
            id, matchId, teamId, teamName, playerId, playerName, eventType,
            periodNumber, matchMinute, pointsAwarded, description,
            secondaryPlayerId, secondaryPlayerName, timestamp,
            matchVersion, scorerFencingToken
        );
    }
}
