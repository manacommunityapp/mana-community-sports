package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.scheduler.SportsTournamentGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SportsTournamentGroupRepository extends JpaRepository<SportsTournamentGroup, Long> {
    List<SportsTournamentGroup> findByConfigIdOrderByGroupOrder(Long configId);
}
