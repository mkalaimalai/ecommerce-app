package com.ecommerce.common.domain.model;

/**
 * Marker interface for value objects.
 * Value objects are immutable and compared by their attributes, not identity.
 * Implementations should:
 * - Be immutable
 * - Override equals() and hashCode() based on all attributes
 * - Have no identity
 */
public interface ValueObject {
}
