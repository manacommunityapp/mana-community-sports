package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

/**
 * Result of a unified schedule save: the persisted config and how many matches
 * were committed.
 */
public record SportsScheduleSaveResponse(SportsTournamentConfigResponse config, int savedMatches) {}
