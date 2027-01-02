package com.manacommunity.sports.legacy.support;

import com.manacommunity.common.user.security.UserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AccessRules {

    private AccessRules() {
    }

    public static void requireCallersSociety(Long communityId, String resource) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            throw new AccessDeniedException("Authentication required for " + resource);
        }
        boolean superAdmin = principal.getAuthorities() != null && principal.getAuthorities().stream()
                .anyMatch(a -> "ROLE_SUPER_ADMIN".equals(a.getAuthority()));
        if (superAdmin) {
            return;
        }
        Long callerCid = principal.getCommunityId();
        if (callerCid == null && principal.getAppUser() != null && principal.getAppUser().getCommunity() != null) {
            callerCid = principal.getAppUser().getCommunity().getId();
        }
        if (callerCid == null || (communityId != null && !callerCid.equals(communityId))) {
            throw new AccessDeniedException("Cross-society access denied for " + resource);
        }
    }
}
