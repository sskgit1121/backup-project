package com.ssk.dto;

import org.springframework.http.HttpStatus;

/**
 * Standardized response envelope. {@code status} carries only the HTTP status code
 * while {@code data} carries a {@code message} and the actual {@code result} payload
 * as its branches.
 */
public record ApiResponse<T>(int status, ApiData<T> data) {

    public record ApiData<T>(String message, T result) {
    }

    public static <T> ApiResponse<T> ok(T result) {
        return ok("OK", result);
    }

    public static <T> ApiResponse<T> ok(String message, T result) {
        return of(HttpStatus.OK, message, result);
    }

    public static <T> ApiResponse<T> created(T result) {
        return created("Created", result);
    }

    public static <T> ApiResponse<T> created(String message, T result) {
        return of(HttpStatus.CREATED, message, result);
    }

    public static <T> ApiResponse<T> of(HttpStatus httpStatus, String message, T result) {
        return new ApiResponse<>(httpStatus.value(), new ApiData<>(message, result));
    }
}
