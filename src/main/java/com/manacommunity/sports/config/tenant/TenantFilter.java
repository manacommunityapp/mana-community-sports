package com.manacommunity.sports.config.tenant;

import com.manacommunity.common.enums.*;
import com.manacommunity.common.user.security.UserPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.regex.Pattern;

/**
 * Servlet filter that extracts the tenant identifier from the
 * {@code X-Tenant-ID} HTTP header and stores it in {@link TenantContext}
 * for the duration of the request.
 * <p>
 * Rejects malformed schema identifiers and blocks non-SUPER_ADMIN callers from
 * switching to another community's schema via an arbitrary {@code X-Tenant-ID} header.
 */
@Component
@Order(1)
public class TenantFilter extends OncePerRequestFilter {

    private static final String TENANT_HEADER = "X-Tenant-ID";
    private static final Pattern SAFE_SCHEMA = Pattern.compile("^[a-z0-9_]{1,63}$");

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String rawTenant = request.getHeader(TENANT_HEADER);
        if (rawTenant != null && !rawTenant.isBlank()) {
            String normalized = rawTenant.trim().toLowerCase();
            if (!SAFE_SCHEMA.matcher(normalized).matches()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid X-Tenant-ID header");
                return;
            }
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserPrincipal principal) {
                boolean isSuperAdmin = auth.getAuthorities() != null && auth.getAuthorities().stream()
                        .anyMatch(a -> "ROLE_SUPER_ADMIN".equalsIgnoreCase(a.getAuthority())
                                || "SUPER_ADMIN".equalsIgnoreCase(a.getAuthority()));
                Long callerCommunityId = principal.getCommunityId();
                if (!isSuperAdmin && callerCommunityId != null && !isMatchingTenant(normalized, callerCommunityId)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Cross-tenant header access denied");
                    return;
                }
            }
            TenantContext.setTenantId(normalized);
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private boolean isMatchingTenant(String tenantSchema, Long communityId) {
        String idStr = String.valueOf(communityId);
        return TenantContext.DEFAULT_SCHEMA.equals(tenantSchema)
                || ("community_" + idStr).equals(tenantSchema)
                || ("tenant_" + idStr).equals(tenantSchema)
                || idStr.equals(tenantSchema);
    }
}

