package com.ssk.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/**
 * Authenticates trusted service-to-service calls that carry the shared
 * {@code X-Internal-Service-Token} header. The authority is merged into the
 * existing JWT authentication so tenant context still comes from the user's token.
 * Does nothing when no valid user authentication is present.
 */
public class InternalServiceTokenFilter extends OncePerRequestFilter {

    public static final String HEADER_NAME = "X-Internal-Service-Token";
    public static final String INTERNAL_AUTHORITY = "internal:service";

    private final String expectedToken;

    public InternalServiceTokenFilter(String expectedToken) {
        this.expectedToken = expectedToken;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {
        String provided = request.getHeader(HEADER_NAME);
        Authentication existing = SecurityContextHolder.getContext().getAuthentication();

        if (expectedToken != null && !expectedToken.isBlank()
                && provided != null
                && existing != null && existing.isAuthenticated()
                && MessageDigest.isEqual(
                        provided.getBytes(StandardCharsets.UTF_8),
                        expectedToken.getBytes(StandardCharsets.UTF_8))) {

            List<GrantedAuthority> authorities = new ArrayList<>(existing.getAuthorities());
            boolean alreadyPresent = authorities.stream()
                    .anyMatch(a -> INTERNAL_AUTHORITY.equals(a.getAuthority()));
            if (!alreadyPresent) {
                authorities.add(new SimpleGrantedAuthority(INTERNAL_AUTHORITY));
            }
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            existing.getPrincipal(), existing.getCredentials(), authorities));
        }

        filterChain.doFilter(request, response);
    }
}
