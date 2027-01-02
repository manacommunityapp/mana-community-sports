package com.manacommunity.sports.legacy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

public record SportsAuctionTeamRequest(
    @NotNull Long configId,
    @NotBlank String teamName,
    @NotBlank String ownerName,
    Long ownerUserId,
    String colorHex,
    @NotNull @Min(1000) Long totalBudget,
    String logoUrl,
    String logoEmoji
) {
    public SportsAuctionTeamRequest(
        Long configId,
        String teamName,
        String ownerName,
        Long ownerUserId,
        String colorHex,
        Long totalBudget
    ) {
        this(configId, teamName, ownerName, ownerUserId, colorHex, totalBudget, null, null);
    }
}
