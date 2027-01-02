package com.manacommunity.sports.legacy.repository;
import com.manacommunity.sports.model.*;

import com.manacommunity.sports.legacy.dto.TournamentTickerView;
import com.manacommunity.sports.model.SportsEvent;
import com.manacommunity.sports.legacy.model.SportsTournament;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface SportsTournamentRepository extends JpaRepository<SportsTournament, Long> {
    @Query("SELECT t FROM SportsTournament t WHERE t.community.id = :communityId ORDER BY t.createdAt DESC")
    List<SportsTournament> findByEventCommunityIdOrderByCreatedAtDesc(@Param("communityId") Long communityId);

    @Query("SELECT COUNT(se) > 0 FROM SportsEvent se WHERE se.id = :eventId AND se.tournament IS NOT NULL")
    boolean existsByEventId(@Param("eventId") Long eventId);

    @Query("SELECT t FROM SportsTournament t WHERE t.id IN (SELECT se.tournament.id FROM SportsEvent se WHERE se.id = :eventId AND se.tournament IS NOT NULL)")
    List<SportsTournament> findByEventIdList(@Param("eventId") Long eventId);

    default Optional<SportsTournament> findByEventId(Long eventId) {
        List<SportsTournament> list = findByEventIdList(eventId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Query("SELECT DISTINCT t FROM SportsTournament t WHERE t.registrationStatus = :status ORDER BY t.createdAt DESC")
    List<SportsTournament> findByRegistrationStatusWithEvents(@Param("status") SportsEvent.EventStatus status);

    @Query("SELECT DISTINCT t FROM SportsTournament t WHERE t.registrationStatus = :status AND t.community.id = :communityId ORDER BY t.createdAt DESC")
    List<SportsTournament> findByRegistrationStatusAndCommunityWithEvents(@Param("status") SportsEvent.EventStatus status, @Param("communityId") Long communityId);

    long countByRegistrationStatusIn(List<SportsEvent.EventStatus> statuses);
    long countByCommunityIdAndRegistrationStatusIn(Long communityId, List<SportsEvent.EventStatus> statuses);

    Optional<SportsTournament> findByIdAndCommunityId(Long id, Long communityId);

    @Query("SELECT t.id AS id, " +
            "       t.name AS name, " +
            "       t.registrationStatus AS registrationStatus, " +
            "       t.eventDateStart AS eventDateStart, " +
            "       t.eventDateEnd AS eventDateEnd, " +
            "       t.registrationDateStart AS registrationDateStart, " +
            "       t.registrationDateEnd AS registrationDateEnd, " +
            "       t.startTime AS startTime, " +
            "       t.dueTime AS dueTime, " +
            "       t.updatedAt AS updatedAt " +
            "FROM SportsTournament t " +
            "WHERE (:communityId IS NULL OR t.community.id = :communityId) " +
            "AND (t.registrationStatus IS NULL OR t.registrationStatus NOT IN (" +
            "    com.manacommunity.sports.model.SportsEvent.EventStatus.COMPLETED, " +
            "    com.manacommunity.sports.model.SportsEvent.EventStatus.CANCELLED, " +
            "    com.manacommunity.sports.model.SportsEvent.EventStatus.DRAFT" +
            ")) " +
            "AND (t.eventDateEnd IS NULL OR t.eventDateEnd >= CURRENT_DATE) " +
            "ORDER BY t.eventDateStart ASC, t.createdAt DESC")
    List<TournamentTickerView> findTickerTournaments(@Param("communityId") Long communityId);

}
