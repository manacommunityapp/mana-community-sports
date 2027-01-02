package com.manacommunity.sports.legacy.sqs;

import lombok.Data;
import org.springframework.stereotype.Component;

@Data
@Component("legacySqsProperties")
public class SqsProperties {
    private boolean enabled = false;
    private String sportsQueueUrl = "";
    private String auctionQueueUrl = "";
    private String externalSyncQueueUrl = "";
    private Queues queues = new Queues();

    @Data
    public static class Queues {
        private String sportsEvents = "mana-sports-events";
        private String auctionNotifications = "mana-auction-notifications";
        private String externalSync = "mana-external-sync";
    }
}
