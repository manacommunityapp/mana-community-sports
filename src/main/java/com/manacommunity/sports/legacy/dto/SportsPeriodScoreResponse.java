package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

public record SportsPeriodScoreResponse(
    Integer periodNumber,
    String periodLabel,
    Integer scoreTeamA,
    Integer scoreTeamB
) {}
