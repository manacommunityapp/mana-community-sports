package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.SportsMatchPoll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface SportsMatchPollRepository extends JpaRepository<SportsMatchPoll, Long> {
    Optional<SportsMatchPoll> findByMatchId(Long matchId);
    List<SportsMatchPoll> findByMatchIdIn(Collection<Long> matchIds);
}
