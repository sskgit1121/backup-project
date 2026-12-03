package com.ssk.config;

import com.nimbusds.jose.JOSEException;
import com.ssk.security.LocalKeyManager;
import com.ssk.security.TenantIdentifierFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class SecurityConfig {

    @Value("${spring.security.oauth2.resourceserver.jwt.secret-key}")
    private String secretKey;

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuer;

    private final LocalKeyManager keyManager;

    public SecurityConfig(LocalKeyManager keyManager) {
        this.keyManager = keyManager;
    }

    /**
     * Chain 1: Public authentication & health endpoints.
     */
    @Bean
    @Order(1)
    public SecurityFilterChain publicSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatchers(matchers -> matchers
                .requestMatchers("/api/v1/auth/login/**", "/api/v1/auth/register", "/api/v1/auth/certs", "/api/v1/auth/certs/**", "/actuator/health", "/actuator/info", "/error")
            )
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

        return http.build();
    }

    /**
     * Chain 2: Protected endpoints using shared hybrid JWT verification and tenant context extraction.
     */
    @Bean
    @Order(2)
    public SecurityFilterChain protectedSecurityFilterChain(
            HttpSecurity http,
            TenantIdentifierFilter tenantFilter) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(JwtSecuritySupport.createJwtAuthenticationConverter()))
            )
            .addFilterAfter(tenantFilter, BearerTokenAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder() throws JOSEException {
        OAuth2TokenValidator<Jwt> validator = JwtSecuritySupport.createTokenValidator(issuer);

        NimbusJwtDecoder asymmetricDecoder = NimbusJwtDecoder
                .withPublicKey(keyManager.getRsaKey().toRSAPublicKey())
                .build();
        asymmetricDecoder.setJwtValidator(validator);

        JwtDecoder symmetricDecoder = JwtSecuritySupport.createSymmetricDecoder(secretKey, validator);

        Map<String, JwtDecoder> decoders = new HashMap<>();
        decoders.put("RS256", asymmetricDecoder);
        decoders.put("HS256", symmetricDecoder);

        return new DelegatingJwtDecoder(decoders::get);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
