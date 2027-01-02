package com.manacommunity.sports.legacy.service;

import com.manacommunity.sports.legacy.dto.VenueRequest;
import com.manacommunity.sports.legacy.dto.VenueResponse;
import com.manacommunity.sports.legacy.model.SportsVenue;

import java.util.List;

public interface SportsVenueService {
    List<VenueResponse> getVenuesByCommunityId(Long communityId);
    List<VenueResponse> getAllVenues();
    SportsVenue getVenueById(Long id);
    VenueResponse getVenueResponseById(Long id);
    VenueResponse createVenue(Long communityId, VenueRequest request);
    VenueResponse updateVenue(Long id, VenueRequest request);
    void deleteVenue(Long id);
}
