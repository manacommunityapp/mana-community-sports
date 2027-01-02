package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.SportsExternalSyncState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SportsExternalSyncStateRepository extends JpaRepository<SportsExternalSyncState, Long> {

    Optional<SportsExternalSyncState> findByFormId(Long formId);

    Optional<SportsExternalSyncState> findByWatchId(String watchId);
}
