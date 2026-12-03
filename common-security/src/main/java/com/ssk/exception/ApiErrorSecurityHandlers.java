package com.ssk.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;

/**
 * Security-layer handlers that emit the standard {@code {status, error}} envelope
 * for authentication (401) and authorization (403) failures.
 */
public final class ApiErrorSecurityHandlers {

    private ApiErrorSecurityHandlers() {
    }

    public static final class AuthenticationEntryPointImpl implements AuthenticationEntryPoint {
        @Override
        public void commence(HttpServletRequest request, HttpServletResponse response,
                             AuthenticationException authException) throws IOException {
            ApiErrorWriter.write(response, request, HttpStatus.UNAUTHORIZED, "Authentication required");
        }
    }

    public static final class AccessDeniedHandlerImpl implements AccessDeniedHandler {
        @Override
        public void handle(HttpServletRequest request, HttpServletResponse response,
                           AccessDeniedException accessDeniedException) throws IOException {
            ApiErrorWriter.write(response, request, HttpStatus.FORBIDDEN, "Access denied");
        }
    }
}
