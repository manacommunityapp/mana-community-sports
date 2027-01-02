package com.manacommunity.sports.legacy.sqs;

public interface SqsMessageHandler {
    String queueName();
    void handle(SqsEventEnvelope envelope) throws Exception;
}
