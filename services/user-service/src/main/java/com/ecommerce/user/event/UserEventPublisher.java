package com.ecommerce.user.event;

import com.ecommerce.common.messaging.event.EventPublisher;
import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.user.domain.User;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class UserEventPublisher {

    private static final String TOPIC = "user-events";
    private final EventPublisher eventPublisher;

    public UserEventPublisher(EventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publishUserRegistered(User user) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("USER_REGISTERED")
                .aggregateId(user.getId().toString())
                .aggregateType("User")
                .occurredOn(Instant.now())
                .payload(Map.of(
                        "userId", user.getId().toString(),
                        "email", user.getEmail(),
                        "firstName", user.getFirstName(),
                        "lastName", user.getLastName()
                ))
                .build();
        eventPublisher.publish(TOPIC, user.getId().toString(), event);
    }
}
