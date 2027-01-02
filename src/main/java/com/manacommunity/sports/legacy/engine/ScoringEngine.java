package com.manacommunity.sports.legacy.engine;

import com.manacommunity.sports.legacy.dto.SportsGenericScoreRequest;
import com.manacommunity.sports.legacy.scheduler.SportsMatchPeriodScore;
import com.manacommunity.sports.legacy.scheduler.SportsScoringConfig;
import com.manacommunity.sports.legacy.scheduler.SportsTournamentMatch;

import java.util.List;
import java.util.Set;

public interface ScoringEngine {
    String getSportType();
    /** Every sport code this engine scores. */
    default Set<String> getSportTypes() { return Set.of(getSportType()); }
    void validateScoreEvent(SportsTournamentMatch match, SportsGenericScoreRequest req);
    boolean checkPeriodWon(SportsTournamentMatch match, SportsMatchPeriodScore period, SportsScoringConfig config);
    boolean checkMatchWon(SportsTournamentMatch match, List<SportsMatchPeriodScore> periods, SportsScoringConfig config);
    String formatScoreTeamA(List<SportsMatchPeriodScore> periods);
    String formatScoreTeamB(List<SportsMatchPeriodScore> periods);
}
