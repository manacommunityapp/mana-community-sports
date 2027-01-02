package com.manacommunity.sports.legacy.dto;

import lombok.Data;

@Data
public class SportsAuctionTeamSummary {
    Long   teamId;
    String teamName;
    String colorHex;
    Long   remainingBudget;
    int    playerCount;
}
