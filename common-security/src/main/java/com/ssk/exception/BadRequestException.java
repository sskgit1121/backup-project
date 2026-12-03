package com.ssk.exception;

/**
 * Thrown when request input is syntactically valid but semantically unacceptable
 * (missing required fields, invalid values). Mapped to HTTP 400.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
