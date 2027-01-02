package com.manacommunity.sports.legacy.sqs;

import java.time.Instant;

public record SqsEventEnvelope(
        String eventId,
        String eventType,
        String aggregateType,
        String aggregateId,
        Long communityId,
        String payloadJson,
        Instant occurredAt
) {
}
