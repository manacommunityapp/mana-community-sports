package com.manacommunity.sports.legacy.dto;

import jakarta.validation.constraints.NotNull;

public record SoldPlayerRequest(
    @NotNull Long playerId,
    @NotNull Long teamId,
    Boolean rtmUsed
) {
    public SoldPlayerRequest(Long playerId, Long teamId) {
        this(playerId, teamId, false);
    }
}
