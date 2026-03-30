package com.ecommerce.common.domain.model;

import java.util.Objects;

/**
 * Base class for entities with identity.
 * Entities are compared by their identity, not their attributes.
 *
 * @param <ID> The type of the entity's identifier
 */
public abstract class Entity<ID> {

    protected ID id;

    protected Entity() {
    }

    protected Entity(ID id) {
        this.id = id;
    }

    public ID getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Entity<?> entity = (Entity<?>) o;
        return Objects.equals(id, entity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
