package com.manacommunity.sports.legacy.service;

import com.manacommunity.sports.legacy.dto.*;
import com.manacommunity.common.user.model.AppUser;

import java.util.Map;

public interface SportsCricHeroesService {

    SportsCricHeroesLinkResponse linkProfile(SportsCricHeroesLinkRequest request, AppUser loggedInUser);

    void unlinkProfile(Long playerId, AppUser loggedInUser);

    SportsCricHeroesProfileResponse getProfile(Long playerId);

    SportsCricHeroesProfileResponse refreshProfile(Long playerId, AppUser loggedInUser);

    SportsCricHeroesProfileResponse previewProfile(String url);

    SportsPlayerRatingResponse getPlayerRating(Long playerId);

    Map<Long, SportsCricHeroesProfileResponse> getLinkedProfiles(Long configId);

    SportsTeamCompositionResponse getTeamComposition(Long configId, Long teamId);
}
