package com.ssk.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared factory helpers for multi-tenant JWT validation, hybrid HS256/RS256 decoding,
 * and role/permission authority extraction.
 */
public final class JwtSecuritySupport {

    private JwtSecuritySupport() {
    }

    public static OAuth2TokenValidator<Jwt> createTokenValidator(String issuer) {
        OAuth2TokenValidator<Jwt> baseValidator = (issuer != null && !issuer.isBlank())
                ? JwtValidators.createDefaultWithIssuer(issuer)
                : JwtValidators.createDefault();

        return new DelegatingOAuth2TokenValidator<>(
                baseValidator,
                jwt -> {
                    String tenantId = jwt.getClaimAsString("tenant_id");
                    Object roles = jwt.getClaim("roles");
                    Object permissions = jwt.getClaim("permissions");

                    boolean validTenant = tenantId != null && !tenantId.isBlank();
                    boolean validRoles = roles instanceof Collection<?> c && !c.isEmpty();
                    boolean validPermissions = (permissions instanceof Collection<?> c && !c.isEmpty())
                            || (permissions instanceof String s && !s.isBlank());

                    if (validTenant && validRoles && validPermissions) {
                        return OAuth2TokenValidatorResult.success();
                    }

                    return OAuth2TokenValidatorResult.failure(
                            new OAuth2Error(
                                    "invalid_token",
                                    "Required tenant or authorization claims are missing",
                                    null
                            )
                    );
                }
        );
    }

    public static JwtDecoder createSymmetricDecoder(String secretKey, OAuth2TokenValidator<Jwt> validator) {
        SecretKeySpec secretKeySpec = new SecretKeySpec(
                secretKey.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(secretKeySpec)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        if (validator != null) {
            decoder.setJwtValidator(validator);
        }
        return decoder;
    }

    public static JwtDecoder createAsymmetricDecoder(String jwkSetUri, OAuth2TokenValidator<Jwt> validator) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withJwkSetUri(jwkSetUri)
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();
        if (validator != null) {
            decoder.setJwtValidator(validator);
        }
        return decoder;
    }

    public static JwtDecoder createHybridDecoder(String secretKey, String jwkSetUri, String issuer) {
        OAuth2TokenValidator<Jwt> validator = createTokenValidator(issuer);
        Map<String, JwtDecoder> decoders = new HashMap<>();

        if (secretKey != null && !secretKey.isBlank()) {
            decoders.put("HS256", createSymmetricDecoder(secretKey, validator));
        }
        if (jwkSetUri != null && !jwkSetUri.isBlank()) {
            decoders.put("RS256", createAsymmetricDecoder(jwkSetUri, validator));
        }

        return new DelegatingJwtDecoder(decoders::get);
    }

    public static Converter<Jwt, ? extends AbstractAuthenticationToken> createJwtAuthenticationConverter() {
        return jwt -> {
            List<GrantedAuthority> authorities = new ArrayList<>();
            addAuthorities(jwt.getClaim("roles"), authorities);
            addAuthorities(jwt.getClaim("permissions"), authorities);
            return new JwtAuthenticationToken(jwt, authorities);
        };
    }

    private static void addAuthorities(Object claim, List<GrantedAuthority> target) {
        if (claim instanceof Collection<?> items) {
            items.stream()
                    .map(Object::toString)
                    .filter(s -> !s.isBlank())
                    .map(SimpleGrantedAuthority::new)
                    .forEach(target::add);
        } else if (claim instanceof String str && !str.isBlank()) {
            Arrays.stream(str.split("[, ]+"))
                    .filter(s -> !s.isBlank())
                    .map(SimpleGrantedAuthority::new)
                    .forEach(target::add);
        }
    }
}
