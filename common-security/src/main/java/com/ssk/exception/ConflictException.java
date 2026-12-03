package com.ssk.exception;

/**
 * Thrown when a request conflicts with the current state of a resource
 * (duplicate entity, insufficient stock, invalid state transition). Mapped to HTTP 409.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
