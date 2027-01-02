package com.manacommunity.sports.legacy.dto;

public record SportsScheduleStatsResponse(
        long totalGames,
        long liveNow,
        long upcoming,
        long completed
) {}
