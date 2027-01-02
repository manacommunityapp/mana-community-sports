package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.SportsOfficial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SportsOfficialRepository extends JpaRepository<SportsOfficial, Long> {

    List<SportsOfficial> findByIsAvailableTrue();

    List<SportsOfficial> findBySportIgnoreCaseAndIsAvailableTrue(String sport);
}
