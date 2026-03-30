package com.ecommerce.common.domain.model;

import com.ecommerce.common.domain.exception.ValidationException;

import java.util.Objects;

/**
 * Value object representing a quantity.
 */
public final class Quantity implements ValueObject, Comparable<Quantity> {

    public static final Quantity ZERO = new Quantity(0);
    public static final Quantity ONE = new Quantity(1);

    private final int value;

    private Quantity(int value) {
        this.value = value;
    }

    public static Quantity of(int value) {
        if (value < 0) {
            throw new ValidationException("quantity", "Quantity cannot be negative: " + value);
        }
        if (value == 0) return ZERO;
        if (value == 1) return ONE;
        return new Quantity(value);
    }

    public int getValue() {
        return value;
    }

    public Quantity add(Quantity other) {
        return Quantity.of(this.value + other.value);
    }

    public Quantity subtract(Quantity other) {
        int result = this.value - other.value;
        if (result < 0) {
            throw new ValidationException("quantity", "Cannot subtract: would result in negative quantity");
        }
        return Quantity.of(result);
    }

    public Quantity multiply(int multiplier) {
        return Quantity.of(this.value * multiplier);
    }

    public boolean isZero() {
        return value == 0;
    }

    public boolean isGreaterThan(Quantity other) {
        return this.value > other.value;
    }

    public boolean isGreaterThanOrEqual(Quantity other) {
        return this.value >= other.value;
    }

    public boolean isLessThan(Quantity other) {
        return this.value < other.value;
    }

    @Override
    public int compareTo(Quantity other) {
        return Integer.compare(this.value, other.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Quantity quantity = (Quantity) o;
        return value == quantity.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
