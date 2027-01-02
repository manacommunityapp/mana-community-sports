package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.dto.SportsMatchResponse;


import java.util.List;

public record SportsTournamentGroupResponse(
    Long                       groupId,
    String                     groupName,
    List<StandingResponse>     standings,
    List<SportsMatchResponse>        matches
) {}
