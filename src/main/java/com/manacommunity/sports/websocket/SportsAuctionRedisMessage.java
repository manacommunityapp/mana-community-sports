package com.manacommunity.sports.websocket;

/**
 * Envelope published to {@value SportsWebSocketRedisConfig#AUCTION_EVENTS_CHANNEL}.
 */
public record SportsAuctionRedisMessage(Long configId, Object payload) {}
