package com.manacommunity.sports.legacy.dto;

public record SportsAuctionTeamPlayerResponse(
        Long id,
        String name,
        String playerName,
        String role,
        String playerRole,
        String category,
        Long soldPrice,
        String status) {
}
