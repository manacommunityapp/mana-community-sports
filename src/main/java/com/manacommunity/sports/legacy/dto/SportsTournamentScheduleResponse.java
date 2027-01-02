package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;
import com.manacommunity.sports.legacy.dto.SportsTournamentGroupResponse;
import com.manacommunity.sports.legacy.dto.RoundResponse;


import java.util.List;

public record SportsTournamentScheduleResponse(
    Long                       configId,
    String                     tournamentName,
    String                     tournamentType,
    int                        totalTeams,
    int                        totalMatches,
    int                        totalRounds,
    java.time.LocalDate        startDate,
    java.time.LocalDate        endDate,
    List<SportsTournamentGroupResponse>        groups,
    List<RoundResponse>        rounds,
    List<SportsMatchResponse>        allMatches
) {}
