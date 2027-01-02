package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.SportsCourt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SportsCourtRepository extends JpaRepository<SportsCourt, Long> {
    List<SportsCourt> findByVenueId(Long venueId);
}
