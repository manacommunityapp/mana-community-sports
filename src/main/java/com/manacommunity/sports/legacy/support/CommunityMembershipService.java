package com.manacommunity.sports.legacy.support;

import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service("legacySportsCommunityMembershipService")
@RequiredArgsConstructor
public class CommunityMembershipService {

    private final AppUserRepository userRepo;

    public boolean isUserAuthorizedForCommunity(AppUser user, Long communityId) {
        if (user == null || communityId == null) {
            return false;
        }
        if (user.hasRole("SUPER_ADMIN") || user.hasRole("ROLE_SUPER_ADMIN")) {
            return true;
        }
        return user.getCommunity() != null && communityId.equals(user.getCommunity().getId());
    }

    public boolean isUserAuthorizedForCommunity(Long userId, Long communityId) {
        if (userId == null || communityId == null) {
            return false;
        }
        return userRepo.findById(userId)
                .map(u -> isUserAuthorizedForCommunity(u, communityId))
                .orElse(false);
    }
}
