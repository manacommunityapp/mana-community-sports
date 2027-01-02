package com.manacommunity.sports.legacy.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EditLastBidRequest(
    @NotNull Long playerId,
    @NotNull Long teamId,
    @NotNull @Min(1) Long bidAmount,
    Boolean rtmUsed
) {}
