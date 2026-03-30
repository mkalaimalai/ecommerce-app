package com.ecommerce.common.messaging.event;

import com.ecommerce.common.domain.event.DomainEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Kafka implementation of EventPublisher.
 */
public class KafkaEventPublisher implements EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String serviceName;

    public KafkaEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            String serviceName) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.serviceName = serviceName;
    }

    @Override
    public void publish(DomainEvent event) {
        IntegrationEvent integrationEvent = toIntegrationEvent(event);
        String topic = resolveTopicName(event);
        publish(topic, event.getAggregateId(), integrationEvent);
    }

    @Override
    public void publish(List<DomainEvent> events) {
        events.forEach(this::publish);
    }

    @Override
    public void publish(String topic, IntegrationEvent event) {
        publish(topic, event.aggregateId(), event);
    }

    @Override
    public void publish(String topic, String key, IntegrationEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            CompletableFuture<SendResult<String, String>> future =
                kafkaTemplate.send(topic, key, payload);

            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Failed to publish event {} to topic {}: {}",
                        event.eventId(), topic, ex.getMessage(), ex);
                } else {
                    log.debug("Published event {} to topic {} partition {} offset {}",
                        event.eventId(), topic,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
                }
            });
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize event {}: {}", event.eventId(), e.getMessage(), e);
            throw new EventPublishingException("Failed to serialize event", e);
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
