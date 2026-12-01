package com.ssk.exception;

import java.time.Instant;

/**
 * Standard error payload returned across all REST microservices.
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
