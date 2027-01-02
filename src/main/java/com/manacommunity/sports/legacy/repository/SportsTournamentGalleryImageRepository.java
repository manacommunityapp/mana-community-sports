package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.SportsTournamentGalleryImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SportsTournamentGalleryImageRepository extends JpaRepository<SportsTournamentGalleryImage, Long> {

    List<SportsTournamentGalleryImage> findByTournamentIdOrderBySortOrderAscIdAsc(Long tournamentId);
}
