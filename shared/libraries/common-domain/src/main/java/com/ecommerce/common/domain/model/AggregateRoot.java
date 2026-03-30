package com.ecommerce.common.domain.model;

import com.ecommerce.common.domain.event.DomainEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class for aggregate roots.
 * Aggregate roots are entities that serve as the entry point to an aggregate.
 * They maintain consistency boundaries and can emit domain events.
 *
 * @param <ID> The type of the aggregate's identifier
 */
public abstract class AggregateRoot<ID> extends Entity<ID> {

    private final List<DomainEvent> domainEvents = new ArrayList<>();
    private Long version;

    protected AggregateRoot() {
        super();
    }

    protected AggregateRoot(ID id) {
        super(id);
    }

    /**
     * Register a domain event to be published when the aggregate is persisted.
     */
    protected void registerEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    /**
     * Get all registered domain events.
     */
    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    /**
     * Clear all registered domain events.
     * Should be called after events have been published.
     */
    public void clearDomainEvents() {
        domainEvents.clear();
    }

    /**
     * Get the version for optimistic locking.
     */
    public Long getVersion() {
        return version;
    }

    /**
     * Set the version for optimistic locking.
     */
    protected void setVersion(Long version) {
        this.version = version;
    }
}
