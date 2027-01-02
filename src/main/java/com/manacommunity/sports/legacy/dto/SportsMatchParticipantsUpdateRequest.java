package com.manacommunity.sports.legacy.dto;

public record SportsMatchParticipantsUpdateRequest(
        Long teamAId,
        Long teamBId,
        String scheduledAt,
        Boolean allowDuplicateInRound
) {
    public SportsMatchParticipantsUpdateRequest(Long teamAId, Long teamBId, String scheduledAt) {
        this(teamAId, teamBId, scheduledAt, Boolean.FALSE);
    }
}
