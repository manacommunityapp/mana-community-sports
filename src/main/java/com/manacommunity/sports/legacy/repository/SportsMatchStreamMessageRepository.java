package com.manacommunity.sports.legacy.repository;

import com.manacommunity.sports.legacy.model.SportsMatchStreamMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SportsMatchStreamMessageRepository extends JpaRepository<SportsMatchStreamMessage, Long> {
    List<SportsMatchStreamMessage> findTop100ByStreamIdOrderByIdDesc(Long streamId);
}
