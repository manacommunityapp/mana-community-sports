package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

import java.time.LocalDateTime;

/**
 * Response DTO for schedule generation log entries.
 */
public record SportsScheduleGenerationLogResponse(
    Long id,
    Long configId,
    Long eventId,
    Long communityId,
    Long generatedBy,
    String generatedByName,
    String action,
    String status,
    String tournamentType,
    Integer totalTeams,
    Integer totalMatches,
    Integer totalGroups,
    Long durationMs,
    String errorMessage,
    LocalDateTime createdAt
) {}
