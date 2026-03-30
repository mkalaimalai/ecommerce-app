package com.ecommerce.common.messaging.event;

import com.ecommerce.common.domain.event.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * No-op implementation of EventPublisher for dev/test profiles where Kafka is not available.
 */
public class NoOpEventPublisher implements EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(NoOpEventPublisher.class);

    @Override
    public void publish(DomainEvent event) {
        log.debug("NoOp: Skipping publish of domain event: {} for aggregate: {}",
                event.getEventType(), event.getAggregateId());
    }

    @Override
    public void publish(List<DomainEvent> events) {
        log.debug("NoOp: Skipping publish of {} domain events", events.size());
    }

    @Override
    public void publish(String topic, IntegrationEvent event) {
        log.debug("NoOp: Skipping publish of integration event: {} to topic: {}",
                event.eventId(), topic);
    }

    @Override
    public void publish(String topic, String key, IntegrationEvent event) {
        log.debug("NoOp: Skipping publish of integration event: {} to topic: {} with key: {}",
                event.eventId(), topic, key);
    }
}
