package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.SportsTournamentAnnouncement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SportsTournamentAnnouncementRepository extends JpaRepository<SportsTournamentAnnouncement, Long> {

    List<SportsTournamentAnnouncement> findByTournamentIdOrderBySortOrderAscIdAsc(Long tournamentId);
}
