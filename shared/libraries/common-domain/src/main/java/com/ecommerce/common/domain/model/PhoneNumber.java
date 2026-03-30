package com.ecommerce.common.domain.model;

import com.ecommerce.common.domain.exception.ValidationException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value object representing a phone number.
 */
public final class PhoneNumber implements ValueObject {

    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^\\+?[1-9]\\d{1,14}$"
    );

    private final String value;

    private PhoneNumber(String value) {
        this.value = value;
    }

    public static PhoneNumber of(String value) {
        Objects.requireNonNull(value, "Phone number cannot be null");
        String normalized = normalizePhoneNumber(value);
        if (!PHONE_PATTERN.matcher(normalized).matches()) {
            throw new ValidationException("phoneNumber", "Invalid phone number format: " + value);
        }
        return new PhoneNumber(normalized);
    }

    private static String normalizePhoneNumber(String value) {
        return value.replaceAll("[\\s\\-().]", "");
    }

    public String getValue() {
        return value;
    }

    public String getFormatted() {
        if (value.length() == 10) {
            return String.format("(%s) %s-%s",
                value.substring(0, 3),
                value.substring(3, 6),
                value.substring(6));
        }
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PhoneNumber that = (PhoneNumber) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
