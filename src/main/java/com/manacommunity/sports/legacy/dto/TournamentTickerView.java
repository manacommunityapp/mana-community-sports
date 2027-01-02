package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.model.*;

import com.manacommunity.sports.model.SportsEvent;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Minimal scalar projection for active/upcoming tournaments shown in the Feed ticker.
 */
public interface TournamentTickerView {
    Long getId();
    String getName();
    SportsEvent.EventStatus getRegistrationStatus();
    LocalDate getEventDateStart();
    LocalDate getEventDateEnd();
    LocalDate getRegistrationDateStart();
    LocalDate getRegistrationDateEnd();
    String getStartTime();
    String getDueTime();
    LocalDateTime getUpdatedAt();
}
