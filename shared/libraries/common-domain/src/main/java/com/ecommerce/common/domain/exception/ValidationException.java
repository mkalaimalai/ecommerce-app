package com.ecommerce.common.domain.exception;

import java.util.Collections;
import java.util.List;

/**
 * Exception thrown when validation fails.
 */
public class ValidationException extends DomainException {

    private final List<ValidationError> errors;

    public ValidationException(String field, String message) {
        super("VALIDATION_ERROR", message);
        this.errors = List.of(new ValidationError(field, message));
    }

    public ValidationException(List<ValidationError> errors) {
        super("VALIDATION_ERROR", "Validation failed: " + errors.size() + " error(s)");
        this.errors = Collections.unmodifiableList(errors);
    }

    public List<ValidationError> getErrors() {
        return errors;
    }

    public record ValidationError(String field, String message) {
    }
}
