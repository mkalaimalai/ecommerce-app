package com.ecommerce.common.messaging.event;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Integration event for cross-service communication.
 * Contains metadata for routing, tracing, and processing.
 */
public record IntegrationEvent(
    UUID eventId,
    String eventType,
    String aggregateId,
    String aggregateType,
    Instant occurredOn,
    String source,
    Map<String, String> metadata,
    Object payload
) {

    @SuppressWarnings("unchecked")
    public Map<String, Object> payloadAsMap() {
        return (Map<String, Object>) payload;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID eventId = UUID.randomUUID();
        private String eventType;
        private String aggregateId;
        private String aggregateType;
        private Instant occurredOn = Instant.now();
        private String source;
        private Map<String, String> metadata = Map.of();
        private Object payload;

        public Builder eventId(UUID eventId) {
            this.eventId = eventId;
            return this;
        }

        public Builder eventType(String eventType) {
            this.eventType = eventType;
            return this;
        }

        public Builder aggregateId(String aggregateId) {
            this.aggregateId = aggregateId;
            return this;
        }

        public Builder aggregateType(String aggregateType) {
            this.aggregateType = aggregateType;
            return this;
        }

        public Builder occurredOn(Instant occurredOn) {
            this.occurredOn = occurredOn;
            return this;
        }

        public Builder source(String source) {
            this.source = source;
            return this;
        }

        public Builder metadata(Map<String, String> metadata) {
            this.metadata = metadata;
            return this;
        }

        public Builder payload(Object payload) {
            this.payload = payload;
            return this;
        }

        public IntegrationEvent build() {
            return new IntegrationEvent(
                eventId, eventType, aggregateId, aggregateType,
                occurredOn, source, metadata, payload
            );
        }
    }
}
