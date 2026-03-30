package com.ecommerce.common.domain.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Base interface for all domain events.
 * Domain events represent something that happened in the domain that domain experts care about.
 */
public interface DomainEvent {

    /**
     * Unique identifier for this event instance.
     */
    UUID getEventId();

    /**
     * When this event occurred.
     */
    Instant getOccurredOn();

    /**
     * The type of event (used for routing/filtering).
     */
    String getEventType();

    /**
     * The aggregate that raised this event.
     */
    String getAggregateId();

    /**
     * The type of aggregate that raised this event.
     */
    String getAggregateType();
}
