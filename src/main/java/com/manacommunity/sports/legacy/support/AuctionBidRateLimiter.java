package com.manacommunity.sports.legacy.support;

import org.springframework.stereotype.Component;

@Component("legacyAuctionBidRateLimiter")
public class AuctionBidRateLimiter {
    public boolean tryAcquireSportsBid(Long configId, Long teamId) {
        return true;
    }
}
