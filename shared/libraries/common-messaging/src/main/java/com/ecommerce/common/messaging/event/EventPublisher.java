package com.ecommerce.common.messaging.event;

import com.ecommerce.common.domain.event.DomainEvent;

import java.util.List;

/**
 * Interface for publishing events to message broker.
 */
public interface EventPublisher {

    /**
     * Publish a single domain event.
     */
    void publish(DomainEvent event);

    /**
     * Publish multiple domain events.
     */
    void publish(List<DomainEvent> events);

    /**
     * Publish an integration event to a specific topic.
     */
    void publish(String topic, IntegrationEvent event);

    /**
     * Publish an integration event with a specific key for partitioning.
     */
    void publish(String topic, String key, IntegrationEvent event);
}
