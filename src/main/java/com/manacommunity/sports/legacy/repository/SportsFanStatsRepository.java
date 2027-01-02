package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.SportsFanStats;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SportsFanStatsRepository extends JpaRepository<SportsFanStats, Long> {

    Optional<SportsFanStats> findByCommunityIdAndUserId(Long communityId, Long userId);

    List<SportsFanStats> findByCommunityIdOrderByTotalPointsDescCorrectPicksDescBestStreakDesc(Long communityId);
}
