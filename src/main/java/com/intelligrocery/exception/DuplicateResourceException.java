package com.intelligrocery.exception;

/**
 * Thrown when an attempt is made to create a resource that already exists
 * (e.g., duplicate SKU, duplicate email).
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

    public DuplicateResourceException(String resource, String field, Object value) {
        super(String.format("%s already exists with %s: '%s'", resource, field, value));
    }
}
