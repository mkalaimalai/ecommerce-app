package com.ecommerce.review.exception;

import java.util.UUID;

public class DuplicateReviewException extends RuntimeException {

    public DuplicateReviewException(UUID productId, UUID userId) {
        super("User " + userId + " has already reviewed product " + productId);
    }
}
