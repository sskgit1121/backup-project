package com.ssk.order.config;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Propagates incoming Bearer JWT Authorization headers across downstream OpenFeign calls
 * and attaches the shared internal service token so saga calls are not blocked by
 * the end user's fine-grained permissions.
 */
@Configuration
public class FeignAuthRelayConfig {

    @Bean
    public RequestInterceptor bearerTokenRelayInterceptor() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
                HttpServletRequest request = attrs.getRequest();
                String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
                if (authHeader != null && !authHeader.isBlank()) {
                    template.header(HttpHeaders.AUTHORIZATION, authHeader);
                }
            }
        };
    }

    @Bean
    public RequestInterceptor internalServiceTokenInterceptor(
            @Value("${app.internal.service-token:${INTERNAL_SERVICE_TOKEN:}}") String serviceToken) {
        return template -> {
            if (serviceToken != null && !serviceToken.isBlank()) {
                template.header("X-Internal-Service-Token", serviceToken);
            }
        };
    }
}
