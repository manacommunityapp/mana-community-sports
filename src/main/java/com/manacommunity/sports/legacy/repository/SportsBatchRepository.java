package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.SportsBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SportsBatchRepository extends JpaRepository<SportsBatch, Long> {

    List<SportsBatch> findByIsActiveTrue();

    List<SportsBatch> findByVenueIdAndIsActiveTrue(Long venueId);

    List<SportsBatch> findByCoachIdAndIsActiveTrue(Long coachId);
}
