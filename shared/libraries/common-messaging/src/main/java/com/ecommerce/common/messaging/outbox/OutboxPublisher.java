package com.ecommerce.common.messaging.outbox;

import com.ecommerce.common.domain.event.DomainEvent;
import com.ecommerce.common.messaging.event.EventPublisher;
import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Event publisher that uses the transactional outbox pattern.
 * Events are first stored in the outbox table within the same transaction,
 * then published asynchronously by the OutboxProcessor.
 */
public class OutboxPublisher implements EventPublisher {

    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private final String serviceName;

    public OutboxPublisher(
            OutboxRepository outboxRepository,
            ObjectMapper objectMapper,
            String serviceName) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
        this.serviceName = serviceName;
    }

    @Override
    @Transactional
    public void publish(DomainEvent event) {
        IntegrationEvent integrationEvent = toIntegrationEvent(event);
        String topic = resolveTopicName(event);
        saveToOutbox(topic, integrationEvent);
    }

    @Override
    @Transactional
    public void publish(List<DomainEvent> events) {
        events.forEach(this::publish);
    }

    @Override
    @Transactional
    public void publish(String topic, IntegrationEvent event) {
        saveToOutbox(topic, event);
    }

    @Override
    @Transactional
    public void publish(String topic, String key, IntegrationEvent event) {
        saveToOutbox(topic, event);
    }

    private void saveToOutbox(String topic, IntegrationEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            OutboxMessage message = new OutboxMessage(
                event.eventId(),
                event.aggregateType(),
                event.aggregateId(),
                event.eventType(),
                topic,
                payload
            );
            outboxRepository.save(message);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize event", e);
        }
    }

    private IntegrationEvent toIntegrationEvent(DomainEvent event) {
        return IntegrationEvent.builder()
            .eventId(event.getEventId())
            .eventType(event.getEventType())
            .aggregateId(event.getAggregateId())
            .aggregateType(event.getAggregateType())
            .occurredOn(event.getOccurredOn())
            .source(serviceName)
            .payload(event)
            .build();
    }

    private String resolveTopicName(DomainEvent event) {
        return event.getAggregateType().toLowerCase() + "-events";
    }
}
