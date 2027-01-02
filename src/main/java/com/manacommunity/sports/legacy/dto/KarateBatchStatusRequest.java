package com.manacommunity.sports.legacy.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class KarateBatchStatusRequest {

    @NotBlank
    private String status;   // UPCOMING, ACTIVE, COMPLETED, CANCELLED
}
