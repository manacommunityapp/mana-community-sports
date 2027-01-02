package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

import java.util.Map;

public record SportsPlayerMatchStatsResponse(
    Long playerId,
    String playerName,
    String teamName,
    String sportType,
    Map<String, Object> stats
) {}
