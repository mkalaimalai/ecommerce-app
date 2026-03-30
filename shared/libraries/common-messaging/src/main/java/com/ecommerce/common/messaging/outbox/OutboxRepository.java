package com.ecommerce.common.messaging.outbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for outbox messages.
 */
public interface OutboxRepository extends JpaRepository<OutboxMessage, UUID> {

    /**
     * Find pending messages to be processed, ordered by creation time.
     */
    @Query("SELECT o FROM OutboxMessage o WHERE o.status = 'PENDING' ORDER BY o.createdAt ASC")
    List<OutboxMessage> findPendingMessages();

    /**
     * Find pending messages with limit.
     */
    @Query(value = "SELECT * FROM outbox_messages WHERE status = 'PENDING' ORDER BY created_at ASC LIMIT :limit FOR UPDATE SKIP LOCKED",
           nativeQuery = true)
    List<OutboxMessage> findPendingMessagesForProcessing(@Param("limit") int limit);

    /**
     * Find failed messages that can be retried.
     */
    @Query("SELECT o FROM OutboxMessage o WHERE o.status = 'FAILED' AND o.retryCount < :maxRetries ORDER BY o.createdAt ASC")
    List<OutboxMessage> findRetryableMessages(@Param("maxRetries") int maxRetries);

    /**
     * Delete processed messages older than specified time.
     */
    @Modifying
    @Query("DELETE FROM OutboxMessage o WHERE o.status = 'PROCESSED' AND o.processedAt < :cutoff")
    int deleteProcessedMessagesBefore(@Param("cutoff") Instant cutoff);

    /**
     * Count pending messages.
     */
    @Query("SELECT COUNT(o) FROM OutboxMessage o WHERE o.status = 'PENDING'")
    long countPendingMessages();
}
