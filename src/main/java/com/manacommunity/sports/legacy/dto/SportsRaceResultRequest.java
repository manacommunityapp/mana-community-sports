package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

import java.util.List;

public record SportsRaceResultRequest(
    Long matchId,
    Long playerId,
    Long teamId,
    Integer heatNumber,
    Integer laneNumber,
    Long finishTimeMillis,
    String formattedTime,
    String raceStatus,
    List<String> splitTimes,
    String notes
) {}
