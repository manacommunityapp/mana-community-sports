package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

/**
 * Request body for PUT /api/tournament/{configId}/matches/status.
 * Updates the status of every match belonging to the config —
 * used by the "Save as Draft" (DRAFT) and "Save & Publish" (PUBLISHED) buttons.
 */
public record SportsMatchStatusUpdateRequest(String status) {}