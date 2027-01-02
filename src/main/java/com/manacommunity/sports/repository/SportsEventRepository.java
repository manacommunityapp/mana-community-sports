package com.manacommunity.sports.repository;

import com.manacommunity.sports.model.SportsEvent;
import com.manacommunity.sports.model.Tournament;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SportsEventRepository extends JpaRepository<SportsEvent, Long> {

    /** Look up an event by its public, non-sequential UUID (used in shareable registration links). */
    Optional<SportsEvent> findByUuid(UUID uuid);

    /** All events currently linked to the given tournament (used to disassociate on tournament delete). */
    List<SportsEvent> findByTournamentId(Long tournamentId);

    List<SportsEvent> findByCommunityIdAndTournamentRegistrationStatusInOrderByEventDateStartAsc(
            Long communityId, List<Tournament.EventStatus> registrationStatuses);

    @Query("""
        SELECT DISTINCT e FROM SportsEvent e
        WHERE e.id IN (
            SELECT r.event.id FROM SportsEventRegistration r
            WHERE (
                r.user.id = :userId
                OR (r.partner.id = :userId AND r.partnerConfirmationStatus = com.manacommunity.sports.model.SportsEventRegistration$PartnerConfirmationStatus.CONFIRMED)
            )
            AND r.status NOT IN (
                com.manacommunity.sports.model.SportsEventRegistration$RegistrationStatus.WITHDRAWN,
                com.manacommunity.sports.model.SportsEventRegistration$RegistrationStatus.REJECTED
            )
        )
        AND e.tournament.registrationStatus <> com.manacommunity.sports.model.Tournament$EventStatus.CANCELLED
        ORDER BY e.eventDateStart ASC
    """)
    List<SportsEvent> findEventsForUser(@Param("userId") Long userId);

    List<SportsEvent> findByTournamentRegistrationStatusOrderByEventDateStartAsc(Tournament.EventStatus registrationStatus);

    List<SportsEvent> findByCommunityIdOrderByEventDateStartDesc(Long communityId);

    List<SportsEvent> findByActiveTrue();

    List<SportsEvent> findByCommunityIdAndActiveTrueOrderByEventDateStartDesc(Long communityId);

    Page<SportsEvent> findByActiveTrue(Pageable pageable);

    Page<SportsEvent> findByCommunityIdAndActiveTrue(Long communityId, Pageable pageable);

    long countByTournamentRegistrationStatus(Tournament.EventStatus registrationStatus);

    long countByCommunityIdAndTournamentRegistrationStatus(Long communityId, Tournament.EventStatus registrationStatus);

    default long countByTournamentRegistrationStatus(SportsEvent.EventStatus registrationStatus) {
        if (registrationStatus == null) return 0L;
        return countByTournamentRegistrationStatus(Tournament.EventStatus.valueOf(registrationStatus.name()));
    }

    default long countByCommunityIdAndTournamentRegistrationStatus(Long communityId, SportsEvent.EventStatus registrationStatus) {
        if (registrationStatus == null) return 0L;
        return countByCommunityIdAndTournamentRegistrationStatus(communityId, Tournament.EventStatus.valueOf(registrationStatus.name()));
    }

    long countByCommunityIdAndTournamentRegistrationStatusIn(Long communityId, List<Tournament.EventStatus> registrationStatuses);

    @Query("""
        SELECT e FROM SportsEvent e
        WHERE e.community.id = :communityId
          AND e.sport.id = :sportId
          AND LOWER(TRIM(e.name)) = LOWER(TRIM(:name))
          AND ((:tournamentId IS NULL AND e.tournament IS NULL) OR (:tournamentId IS NOT NULL AND e.tournament.id = :tournamentId))
          AND e.createdAt >= :since
        ORDER BY e.createdAt DESC
    """)
    List<SportsEvent> findRecentDuplicates(
            @Param("communityId") Long communityId,
            @Param("sportId") Long sportId,
            @Param("name") String name,
            @Param("tournamentId") Long tournamentId,
            @Param("since") java.time.LocalDateTime since);
}
