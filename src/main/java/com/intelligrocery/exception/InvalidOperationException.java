package com.intelligrocery.exception;

/**
 * Thrown when a business operation is invalid in the current state
 * (e.g., trying to cancel a delivered order).
 */
public class InvalidOperationException extends RuntimeException {

    public InvalidOperationException(String message) {
        super(message);
    }
}
