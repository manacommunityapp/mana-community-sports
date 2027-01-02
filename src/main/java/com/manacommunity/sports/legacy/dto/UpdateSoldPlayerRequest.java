package com.manacommunity.sports.legacy.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateSoldPlayerRequest(
    @NotNull Long playerId,
    @NotNull Long teamId,
    @NotNull @Min(1) Long soldPrice,
    Boolean rtmUsed
) {}
