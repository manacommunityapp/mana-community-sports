package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Unified, deferred save payload: the tournament config plus the full set of
 * customized matches, persisted together in a single transaction by
 * POST /api/tournament/schedule/save.
 */
public record SportsScheduleSaveRequest(
    Long                                 configId,   // null => create a new config
    String                               status,     // "DRAFT" | "PUBLISHED"
    @Valid SportsTournamentConfigRequest       config,
    List<SportsBulkMatchSaveRequest.MatchData> matches
) {}
