package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

public record SportsScoringConfigResponse(
    Long id,
    Long configId,
    String sportType,
    Integer periodsCount,
    Integer pointsToWinPeriod,
    Boolean mustWinByTwo,
    Integer periodsToWin,
    Integer periodDurationMinutes,
    Boolean hasOvertime,
    Boolean hasPenaltyShootout,
    Integer tiebreakPointsToWin,
    Integer oversPerInnings,
    Integer maxOversPerBowler,
    Integer ballsPerOver,
    Integer breakDurationMinutes,
    Integer targetScore,
    String scoringRulesJson
) {}
