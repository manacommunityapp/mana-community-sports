package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

import java.util.List;

public record SportsGenericMatchStateResponse(
    Long matchId,
    String status,
    String sportType,
    Long teamAId,
    String teamAName,
    String teamAColor,
    Long teamBId,
    String teamBName,
    String teamBColor,
    Integer currentPeriod,
    Integer scoreTeamA,
    Integer scoreTeamB,
    Integer periodsWonA,
    Integer periodsWonB,
    List<SportsPeriodScoreResponse> periods,
    List<SportsGenericScoreResponse> recentEvents,
    SportsScoringConfigResponse scoringConfig,
    Long matchVersion,
    Long scorerFencingToken,
    String teamALogo,
    String teamBLogo,
    Long tossWinnerTeamId,
    String tossDecision
) {
    public SportsGenericMatchStateResponse(
        Long matchId,
        String status,
        String sportType,
        Long teamAId,
        String teamAName,
        String teamAColor,
        Long teamBId,
        String teamBName,
        String teamBColor,
        Integer currentPeriod,
        Integer scoreTeamA,
        Integer scoreTeamB,
        Integer periodsWonA,
        Integer periodsWonB,
        List<SportsPeriodScoreResponse> periods,
        List<SportsGenericScoreResponse> recentEvents,
        SportsScoringConfigResponse scoringConfig,
        Long matchVersion,
        Long scorerFencingToken,
        String teamALogo,
        String teamBLogo
    ) {
        this(matchId, status, sportType, teamAId, teamAName, teamAColor, teamBId, teamBName,
             teamBColor, currentPeriod, scoreTeamA, scoreTeamB, periodsWonA, periodsWonB,
             periods, recentEvents, scoringConfig, matchVersion, scorerFencingToken, teamALogo, teamBLogo, null, null);
    }

    public SportsGenericMatchStateResponse(
        Long matchId,
        String status,
        String sportType,
        Long teamAId,
        String teamAName,
        String teamAColor,
        Long teamBId,
        String teamBName,
        String teamBColor,
        Integer currentPeriod,
        Integer scoreTeamA,
        Integer scoreTeamB,
        Integer periodsWonA,
        Integer periodsWonB,
        List<SportsPeriodScoreResponse> periods,
        List<SportsGenericScoreResponse> recentEvents,
        SportsScoringConfigResponse scoringConfig,
        Long matchVersion,
        Long scorerFencingToken
    ) {
        this(matchId, status, sportType, teamAId, teamAName, teamAColor, teamBId, teamBName,
             teamBColor, currentPeriod, scoreTeamA, scoreTeamB, periodsWonA, periodsWonB,
             periods, recentEvents, scoringConfig, matchVersion, scorerFencingToken, null, null);
    }

    public SportsGenericMatchStateResponse(
        Long matchId,
        String status,
        String sportType,
        Long teamAId,
        String teamAName,
        String teamAColor,
        Long teamBId,
        String teamBName,
        String teamBColor,
        Integer currentPeriod,
        Integer scoreTeamA,
        Integer scoreTeamB,
        Integer periodsWonA,
        Integer periodsWonB,
        List<SportsPeriodScoreResponse> periods,
        List<SportsGenericScoreResponse> recentEvents,
        SportsScoringConfigResponse scoringConfig
    ) {
        this(matchId, status, sportType, teamAId, teamAName, teamAColor, teamBId, teamBName,
             teamBColor, currentPeriod, scoreTeamA, scoreTeamB, periodsWonA, periodsWonB,
             periods, recentEvents, scoringConfig, null, null);
    }
}
