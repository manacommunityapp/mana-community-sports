package com.manacommunity.sports.legacy.sqs;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.manacommunity.sports.legacy.service.SportsCricHeroesService;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.repository.AppUserRepository;
import com.manacommunity.sports.legacy.sqs.SqsEventEnvelope;
import com.manacommunity.sports.legacy.sqs.SqsMessageHandler;
import com.manacommunity.sports.legacy.sqs.SqsProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * SQS-7 consumer for {@code mana-external-sync}.
 * Offloads external CricHeroes HTML scraping jobs from web request threads and schedulers.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ExternalSyncSqsHandler implements SqsMessageHandler {

    private final SportsCricHeroesService cricHeroesService;
    private final AppUserRepository userRepository;
    private final SqsProperties sqsProperties;
    private final ObjectMapper objectMapper;

    @Override
    public String queueName() {
        return sqsProperties.getQueues().getExternalSync();
    }

    @Override
    public void handle(SqsEventEnvelope envelope) throws Exception {
        if (!"CRICHEROES_REFRESH".equals(envelope.eventType())) {
            return;
        }
        JsonNode node = objectMapper.readTree(envelope.payloadJson());
        if (!node.has("playerId")) {
            log.warn("Malformed CRICHEROES_REFRESH SQS message eventId={}", envelope.eventId());
            return;
        }
        long playerId = node.get("playerId").asLong();
        AppUser user = node.has("userId") && !node.get("userId").isNull()
                ? userRepository.findById(node.get("userId").asLong()).orElse(null)
                : null;
        cricHeroesService.refreshProfile(playerId, user);
    }
}
