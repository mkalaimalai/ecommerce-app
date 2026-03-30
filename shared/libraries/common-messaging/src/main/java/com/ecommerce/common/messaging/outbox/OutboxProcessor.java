package com.ecommerce.common.messaging.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Processes outbox messages and publishes them to Kafka.
 * Runs on a scheduled basis to ensure reliable event delivery.
 */
public class OutboxProcessor {

    private static final Logger log = LoggerFactory.getLogger(OutboxProcessor.class);
    private static final int BATCH_SIZE = 100;
    private static final int MAX_RETRIES = 5;
    private static final int RETENTION_DAYS = 7;

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OutboxProcessor(
            OutboxRepository outboxRepository,
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelayString = "${outbox.processing.interval:1000}")
    @Transactional
    public void processOutbox() {
        List<OutboxMessage> messages = outboxRepository.findPendingMessagesForProcessing(BATCH_SIZE);

        if (messages.isEmpty()) {
            return;
        }

        log.debug("Processing {} outbox messages", messages.size());

        for (OutboxMessage message : messages) {
            try {
                publishMessage(message);
                message.markAsProcessed();
                outboxRepository.save(message);
                log.debug("Successfully processed outbox message {}", message.getId());
            } catch (Exception e) {
                log.error("Failed to process outbox message {}: {}", message.getId(), e.getMessage());
                message.markAsFailed(e.getMessage());
                outboxRepository.save(message);
            }
        }
    }

    @Scheduled(fixedDelayString = "${outbox.retry.interval:60000}")
    @Transactional
    public void retryFailedMessages() {
        List<OutboxMessage> messages = outboxRepository.findRetryableMessages(MAX_RETRIES);

        if (messages.isEmpty()) {
            return;
        }

        log.info("Retrying {} failed outbox messages", messages.size());

        for (OutboxMessage message : messages) {
            message.retry();
            outboxRepository.save(message);
        }
    }

    @Scheduled(cron = "${outbox.cleanup.cron:0 0 2 * * ?}")
    @Transactional
    public void cleanupProcessedMessages() {
        Instant cutoff = Instant.now().minus(RETENTION_DAYS, ChronoUnit.DAYS);
        int deleted = outboxRepository.deleteProcessedMessagesBefore(cutoff);
        log.info("Cleaned up {} processed outbox messages", deleted);
    }

    private void publishMessage(OutboxMessage message) {
        kafkaTemplate.send(
            message.getTopic(),
            message.getAggregateId(),
            message.getPayload()
        ).join();
    }
}
