package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.KarateProgram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KarateProgramRepository extends JpaRepository<KarateProgram, Long> {
    List<KarateProgram> findByCommunityIdOrderByCreatedAtDesc(Long communityId);
}
