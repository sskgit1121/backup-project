package com.ssk.dto;

import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * Standardized error envelope, distinct from {@link ApiResponse}. Errors surface
 * under a top-level {@code error} key so clients can branch on its presence instead
 * of inspecting the HTTP status or message text.
 */
public record ApiErrorResponse(int status, ApiError error) {

    public record ApiError(String message, Map<String, Object> details) {
    }

    public static ApiErrorResponse of(HttpStatus httpStatus, String message, Map<String, Object> details) {
        return new ApiErrorResponse(httpStatus.value(), new ApiError(message, details));
    }
}
