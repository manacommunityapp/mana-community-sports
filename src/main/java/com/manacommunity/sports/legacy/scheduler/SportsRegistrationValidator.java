package com.manacommunity.sports.legacy.scheduler;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

import com.manacommunity.sports.legacy.dto.SportsTournamentConfigRequest;
import com.manacommunity.sports.legacy.model.SportsAuctionTeam;
import com.manacommunity.sports.legacy.repository.SportsAuctionTeamRepository;
import com.manacommunity.common.exception.InvalidInputException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Validates the teams/registrations a tournament will be generated from before
 * any schedule is built.
 */
@Service
@RequiredArgsConstructor
public class SportsRegistrationValidator {

    private final SportsAuctionTeamRepository teamRepo;

    /**
     * Resolves the requested team IDs and verifies the count matches
     * {@code totalTeams}. Throws {@link IllegalArgumentException} on mismatch.
     */
    public List<SportsAuctionTeam> validateTeams(SportsTournamentConfigRequest req) {
        List<SportsAuctionTeam> teams = teamRepo.findAllById(req.teamIds());
        if (teams.size() != req.totalTeams()) {
            throw new InvalidInputException(
                "Expected " + req.totalTeams() + " teams, got " + teams.size());
        }
        return teams;
    }
}
