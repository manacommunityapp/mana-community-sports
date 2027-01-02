package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.SportsTournamentTimelineEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SportsTournamentTimelineEntryRepository extends JpaRepository<SportsTournamentTimelineEntry, Long> {

    List<SportsTournamentTimelineEntry> findByTournamentIdOrderBySortOrderAscIdAsc(Long tournamentId);
}
