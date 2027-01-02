package com.manacommunity.sports.legacy.dto;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

import jakarta.validation.constraints.NotBlank;

public record SportsRescheduleRequest(
    @NotBlank String scheduledAt,
    String venue,
    String court
) {
    public SportsRescheduleRequest(String scheduledAt, String venue) {
        this(scheduledAt, venue, null);
    }
}
