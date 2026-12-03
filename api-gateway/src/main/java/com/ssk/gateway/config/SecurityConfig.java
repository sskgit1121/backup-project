package com.ssk.gateway.config;

import com.nimbusds.jwt.JWTParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Edge security for the gateway: validates bearer JWTs (HS256/RS256 hybrid) before
 * routing. Public auth endpoints stay reachable; everything else requires a token.
 * Downstream services re-validate the same token and enforce tenant isolation.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http, ReactiveJwtDecoder jwtDecoder) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(auth -> auth
                        .pathMatchers("/actuator/health", "/actuator/info", "/error").permitAll()
                        .pathMatchers("/api/v1/auth/**").permitAll()
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtDecoder(jwtDecoder)))
                .build();
    }

    @Bean
    public ReactiveJwtDecoder jwtDecoder(
            @Value("${spring.security.oauth2.resourceserver.jwt.secret-key:}") String secretKey,
            @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri:}") String jwkSetUri,
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:}") String issuer) {

        OAuth2TokenValidator<org.springframework.security.oauth2.jwt.Jwt> validator =
                (issuer != null && !issuer.isBlank())
                        ? JwtValidators.createDefaultWithIssuer(issuer)
                        : JwtValidators.createDefault();

        Map<String, ReactiveJwtDecoder> decoders = new HashMap<>();
        if (secretKey != null && !secretKey.isBlank()) {
            SecretKeySpec key = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            NimbusReactiveJwtDecoder hs = NimbusReactiveJwtDecoder
                    .withSecretKey(key)
                    .macAlgorithm(MacAlgorithm.HS256)
                    .build();
            hs.setJwtValidator(validator);
            decoders.put("HS256", hs);
        }
        if (jwkSetUri != null && !jwkSetUri.isBlank()) {
            NimbusReactiveJwtDecoder rs = NimbusReactiveJwtDecoder
                    .withJwkSetUri(jwkSetUri)
                    .jwsAlgorithm(SignatureAlgorithm.RS256)
                    .build();
            rs.setJwtValidator(validator);
            decoders.put("RS256", rs);
        }

        Function<String, ReactiveJwtDecoder> resolver = decoders::get;
        return token -> {
            try {
                Object alg = JWTParser.parse(token).getHeader().toJSONObject().get("alg");
                ReactiveJwtDecoder delegate = alg == null ? null : resolver.apply(alg.toString());
                if (delegate == null) {
                    return Mono.error(new JwtException("Unsupported or missing token signature algorithm"));
                }
                return delegate.decode(token);
            } catch (JwtException e) {
                return Mono.error(e);
            } catch (Exception e) {
                return Mono.error(new JwtException("Failed to decode JWT: " + e.getMessage(), e));
            }
        };
    }
}
