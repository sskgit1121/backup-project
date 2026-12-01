package com.ssk.config;

import com.nimbusds.jwt.JWTParser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.util.function.Function;

/**
 * Strategy-based {@link JwtDecoder} that inspects the token header {@code alg}
 * and delegates verification to the matching decoder (e.g., RS256 vs HS256).
 */
public class DelegatingJwtDecoder implements JwtDecoder {

    private final Function<String, JwtDecoder> decoderResolver;

    public DelegatingJwtDecoder(Function<String, JwtDecoder> decoderResolver) {
        this.decoderResolver = decoderResolver;
    }

    @Override
    public Jwt decode(String token) throws JwtException {
        try {
            Object algClaim = JWTParser.parse(token).getHeader().toJSONObject().get("alg");
            if (algClaim == null) {
                throw new JwtException("Missing signature algorithm 'alg' in token header.");
            }
            String algorithm = algClaim.toString();

            JwtDecoder delegate = decoderResolver.apply(algorithm);
            if (delegate == null) {
                throw new JwtException("No matching decoder configured for token signature algorithm: " + algorithm);
            }

            return delegate.decode(token);
        } catch (JwtException e) {
            throw e;
        } catch (Exception e) {
            throw new JwtException("Failed to decode hybrid JWT token: " + e.getMessage(), e);
        }
    }
}
