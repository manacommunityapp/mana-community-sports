package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

public record SportsGenericLeaderboardEntry(
    Long playerId,
    String playerName,
    Long teamId,
    String teamName,
    String category,
    Integer value,
    Integer matchesPlayed,
    Integer rank
) {}
