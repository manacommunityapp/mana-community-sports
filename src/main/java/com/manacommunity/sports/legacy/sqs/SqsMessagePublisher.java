package com.manacommunity.sports.legacy.sqs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Map;

@Slf4j
@Component("legacySqsMessagePublisher")
public class SqsMessagePublisher {

    public void publish(String queueUrl, Object payload) {
        log.debug("SQS publish noop to {}", queueUrl);
    }

    public void publishEvent(String queueName, String eventType, Map<String, Object> payload) {
        log.debug("SQS publishEvent noop queue={} type={}", queueName, eventType);
    }

    public boolean publish(String queueName, String eventType, Object payload, Runnable localFallback) {
        log.debug("SQS fallback execution queue={} type={}", queueName, eventType);
        if (localFallback != null) {
            localFallback.run();
        }
        return false;
    }

    public void publishAfterCommit(String queueName, String eventType, Object payload, Runnable localFallback) {
        if (TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publish(queueName, eventType, payload, localFallback);
                }
            });
        } else {
            publish(queueName, eventType, payload, localFallback);
        }
    }
}
