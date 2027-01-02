package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.dto.SportsMatchResponse;


import java.util.List;

public record RoundResponse(
    String              roundName,
    int                 roundNumber,
    List<SportsMatchResponse> matches
) {}
