package com.manacommunity.sports.legacy.dto;

import lombok.Data;

@Data
public class KarateEnrollRequest {
    private Long currentBeltId;    // optional — student's current belt
}
