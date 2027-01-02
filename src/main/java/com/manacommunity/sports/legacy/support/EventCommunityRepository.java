package com.manacommunity.sports.legacy.support;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("legacySportsEventCommunityRepository")
public interface EventCommunityRepository extends JpaRepository<EventCommunity, Long> {
}
