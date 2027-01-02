package com.manacommunity.sports.legacy.scheduler;
import com.manacommunity.sports.legacy.repository.*;
import com.manacommunity.sports.legacy.model.*;
import com.manacommunity.sports.legacy.dto.*;

import com.manacommunity.sports.legacy.dto.SportsScheduleStatsResponse;
import com.manacommunity.common.user.model.AppUser;

public interface SportsScheduleAllEventsService {
    SportsScheduleStatsResponse getStats(AppUser user);
    long getTotalGames(AppUser user);
    long getLiveGames(AppUser user);
    long getUpcomingGames(AppUser user);
    long getCompletedGames(AppUser user);
}
