package com.manacommunity.sports.legacy.support;

import com.manacommunity.common.model.Community;
import com.manacommunity.sports.repository.CommunityRepository;
import com.manacommunity.sports.response.CommunityResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("legacySportsCommunityService")
@RequiredArgsConstructor
public class CommunityService {

    private final CommunityRepository communityRepository;

    public List<CommunityResponse> getAllCommunities() {
        return communityRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    private CommunityResponse toResponse(Community c) {
        CommunityResponse r = new CommunityResponse();
        r.setId(c.getId());
        r.setName(c.getName());
        r.setType(c.getType());
        r.setCity(c.getCity());
        r.setState(c.getState());
        r.setArea(c.getArea());
        r.setSubtype(c.getSubtype());
        r.setInviteCode(c.getInviteCode());
        r.setActive(c.getActive());
        return r;
    }
}
