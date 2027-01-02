package com.manacommunity.sports.legacy.service;
import com.manacommunity.sports.model.*;

import com.manacommunity.sports.legacy.dto.SportsTournamentRequest;
import com.manacommunity.sports.model.SportsEvent;
import com.manacommunity.sports.legacy.model.SportsTournament;
import java.util.List;

public interface SportsTournamentService {
    List<SportsTournament> getAllTournaments();
    List<SportsTournament> getCommunityTournaments(Long communityId);
    SportsTournament getTournamentById(Long id);
    void deleteTournament(Long id);
    SportsTournament saveTournamentRecord(SportsTournamentRequest req, Boolean allowAdminChat);
    /** Update an existing tournament in place (identified by id). Never inserts a new record. */
    SportsTournament updateTournamentRecord(Long id, SportsTournamentRequest req, Boolean allowAdminChat);
    SportsTournament updateStatus(Long id, String status);
}
