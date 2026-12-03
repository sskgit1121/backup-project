package com.ssk.autoconfigure;

import com.ssk.config.JwtSecuritySupport;
import com.ssk.exception.ApiErrorSecurityHandlers;
import com.ssk.exception.GlobalExceptionHandler;
import com.ssk.security.InternalServiceTokenFilter;
import com.ssk.security.TenantIdentifierFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Shared Spring Boot AutoConfiguration providing multi-tenant JWT security,
 * servlet filter wiring, and standardized exception handling.
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableMethodSecurity
public class CommonSecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public TenantIdentifierFilter tenantIdentifierFilter() {
        return new TenantIdentifierFilter();
    }

    @Bean
    @ConditionalOnMissingBean(name = "tenantFilterServletRegistration")
    public FilterRegistrationBean<TenantIdentifierFilter> tenantFilterServletRegistration(
            TenantIdentifierFilter tenantFilter) {
        FilterRegistrationBean<TenantIdentifierFilter> registration =
                new FilterRegistrationBean<>(tenantFilter);
        // Execute strictly inside Spring Security's filter chain.
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    @ConditionalOnMissingBean
    public InternalServiceTokenFilter internalServiceTokenFilter(
            @Value("${app.internal.service-token:${INTERNAL_SERVICE_TOKEN:}}") String serviceToken) {
        return new InternalServiceTokenFilter(serviceToken);
    }

    @Bean
    @ConditionalOnMissingBean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "spring.security.oauth2.resourceserver.jwt", name = "secret-key")
    public JwtDecoder jwtDecoder(
            @Value("${spring.security.oauth2.resourceserver.jwt.secret-key}") String secretKey,
            @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri:}") String jwkSetUri,
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:}") String issuer) {
        return JwtSecuritySupport.createHybridDecoder(secretKey, jwkSetUri, issuer);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBean(JwtDecoder.class)
    public SecurityFilterChain defaultMultiTenantSecurityFilterChain(
            HttpSecurity http,
            JwtDecoder jwtDecoder,
            TenantIdentifierFilter tenantFilter,
            InternalServiceTokenFilter internalServiceTokenFilter) throws Exception {
        Converter<Jwt, ? extends AbstractAuthenticationToken> jwtConverter =
                JwtSecuritySupport.createJwtAuthenticationConverter();

        http
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(new ApiErrorSecurityHandlers.AuthenticationEntryPointImpl())
                .accessDeniedHandler(new ApiErrorSecurityHandlers.AccessDeniedHandlerImpl())
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health", "/actuator/info", "/error").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.decoder(jwtDecoder).jwtAuthenticationConverter(jwtConverter))
                .authenticationEntryPoint(new ApiErrorSecurityHandlers.AuthenticationEntryPointImpl())
            )
            .addFilterAfter(tenantFilter, BearerTokenAuthenticationFilter.class)
            .addFilterAfter(internalServiceTokenFilter, TenantIdentifierFilter.class);

        return http.build();
    }
}
