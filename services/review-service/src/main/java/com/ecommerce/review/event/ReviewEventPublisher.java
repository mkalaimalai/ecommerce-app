package com.ecommerce.review.event;

import com.ecommerce.common.messaging.event.EventPublisher;
import com.ecommerce.common.messaging.event.IntegrationEvent;
import com.ecommerce.review.domain.Review;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ReviewEventPublisher {

    private static final String TOPIC = "review-events";
    private final EventPublisher eventPublisher;

    public void publishReviewCreated(Review review) {
        IntegrationEvent event = IntegrationEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("REVIEW_CREATED")
                .aggregateId(review.getId().toString())
                .aggregateType("Review")
                .occurredOn(Instant.now())
                .payload(Map.<String, Object>of(
                        "reviewId", review.getId().toString(),
                        "productId", review.getProductId().toString(),
                        "userId", review.getUserId().toString(),
                        "rating", review.getRating()
                ))
                .build();
        eventPublisher.publish(TOPIC, review.getProductId().toString(), event);
    }
}
