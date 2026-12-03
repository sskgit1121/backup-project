package com.ssk.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ssk.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Serializes {@link ApiErrorResponse} payloads for contexts outside
 * {@link GlobalExceptionHandler} (security filters, servlet filters).
 */
public final class ApiErrorWriter {

    private static final ObjectMapper MAPPER = new ObjectMapper().registerModule(new JavaTimeModule());

    private ApiErrorWriter() {
    }

    public static void write(HttpServletResponse response, HttpServletRequest request,
                             HttpStatus status, String message) throws IOException {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("error", status.getReasonPhrase());
        details.put("path", request.getRequestURI());
        details.put("timestamp", Instant.now());
        ApiErrorResponse body = ApiErrorResponse.of(status, message, details);

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        MAPPER.writeValue(response.getWriter(), body);
    }
}
