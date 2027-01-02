package com.manacommunity.sports.legacy.email;
import com.manacommunity.sports.model.*;
import com.manacommunity.sports.email.EmailSupport;
import com.manacommunity.common.util.EmailTemplateRenderer;
import com.manacommunity.sports.email.EmailService;
import com.manacommunity.common.enums.EmailTemplate;

import com.manacommunity.sports.model.SportsEvent;

/**
 * Published after a tournament's status is committed to the DB.
 * Consumed by {@link SportsTournamentEmailEventListener} to fire bulk emails
 * off the HTTP thread, after the transaction is guaranteed committed.
 */
public record SportsTournamentStatusChangedEvent(Long tournamentId, SportsEvent.EventStatus newStatus) {}
