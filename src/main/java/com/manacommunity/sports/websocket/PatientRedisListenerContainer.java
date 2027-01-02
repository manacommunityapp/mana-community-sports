package com.manacommunity.sports.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

import java.time.Duration;

/**
 * Retries Redis Pub/Sub listener registration while the container starts so transient startup
 * lag on the Redis container does not abort service boot.
 */
@Slf4j
public class PatientRedisListenerContainer extends RedisMessageListenerContainer {

    private final Duration patience;
    private final Duration pause;

    public PatientRedisListenerContainer(Duration patience, Duration pause) {
        this.patience = patience;
        this.pause = pause;
    }

    @Override
    public void start() {
        long giveUpAt = System.nanoTime() + patience.toNanos();
        while (true) {
            try {
                super.start();
                return;
            } catch (RuntimeException failure) {
                if (!isUnreachable(failure) || System.nanoTime() >= giveUpAt) {
                    throw failure;
                }
                log.warn("Redis did not answer while starting, retrying: {}",
                        NestedExceptionUtils.getMostSpecificCause(failure).getMessage());
                super.stop();
                pause(failure);
            }
        }
    }

    private void pause(RuntimeException failure) {
        try {
            Thread.sleep(pause.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw failure;
        }
    }

    private static boolean isUnreachable(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof RedisConnectionFailureException) {
                return true;
            }
        }
        return false;
    }
}
