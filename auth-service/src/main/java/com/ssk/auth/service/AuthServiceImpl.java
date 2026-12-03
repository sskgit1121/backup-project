package com.ssk.auth.service;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.ssk.auth.config.TenantInviteProperties;
import com.ssk.auth.dto.AuthResponse;
import com.ssk.auth.dto.RegisterRequest;
import com.ssk.auth.model.UserEntity;
import com.ssk.auth.repository.UserAuthorizationRepository;
import com.ssk.exception.BadRequestException;
import com.ssk.exception.ConflictException;
import com.ssk.security.LocalKeyManager;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    private final LocalKeyManager keyManager;
    private final UserAuthorizationRepository authorizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;
    private final TenantInviteProperties tenantInviteProperties;
    private final String issuer;
    private final String secretKey;

    public AuthServiceImpl(
            LocalKeyManager keyManager,
            UserAuthorizationRepository authorizationRepository,
            PasswordEncoder passwordEncoder,
            EntityManager entityManager,
            TenantInviteProperties tenantInviteProperties,
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuer,
            @Value("${spring.security.oauth2.resourceserver.jwt.secret-key}") String secretKey) {
        this.keyManager = keyManager;
        this.authorizationRepository = authorizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.entityManager = entityManager;
        this.tenantInviteProperties = tenantInviteProperties;
        this.issuer = issuer;
        this.secretKey = secretKey;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String expectedInviteKey = tenantInviteProperties.getInviteKeys().get(request.tenantId());
        if (expectedInviteKey == null || expectedInviteKey.isBlank()
                || !MessageDigest.isEqual(
                        request.inviteKey().getBytes(StandardCharsets.UTF_8),
                        expectedInviteKey.getBytes(StandardCharsets.UTF_8))) {
            throw new BadRequestException("Invalid tenant or invite key");
        }

        authorizationRepository
                .findByEmailIgnoreCaseAndTenantIdIgnoreCase(request.username(), request.tenantId())
                .ifPresent(existing -> {
                    throw new ConflictException("User already exists in tenant: " + request.tenantId());
                });

        UserEntity user = new UserEntity();
        user.setEmail(request.username());
        user.setTenantId(request.tenantId());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        UserEntity saved = authorizationRepository.save(user);

        String roleName = authorizationRepository.countByTenantId(request.tenantId()) <= 1
                ? "ROLE_TENANT_ADMIN" : resolveWorkerRole(request.role());

        entityManager.createNativeQuery("""
                INSERT INTO public.t_user_roles (user_id, role_id)
                SELECT :userId, r.id FROM public.t_roles r WHERE r.role_name = :roleName
                ON CONFLICT DO NOTHING
                """)
                .setParameter("userId", saved.getId())
                .setParameter("roleName", roleName)
                .executeUpdate();

        return buildAuthResponse(saved.getEmail(), saved.getTenantId(), true);
    }

    @Override
    public AuthResponse login(String username, String tenantId, String password, boolean asymmetric) {
        if (username == null || username.isBlank() || tenantId == null || tenantId.isBlank()
                || password == null || password.isBlank()) {
            throw new BadRequestException("username, tenantId, and password are required");
        }

        UserEntity user = authorizationRepository
                .findByEmailIgnoreCaseAndTenantIdIgnoreCase(username, tenantId)
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        return buildAuthResponse(username, tenantId, asymmetric);
    }

    @Override
    public Map<String, Object> getPublicCerts() {
        return keyManager.getPublicJwkSet().toJSONObject();
    }

    private static final java.util.Set<String> WORKER_ROLES = java.util.Set.of(
            "ROLE_USER", "ROLE_CASHIER", "ROLE_STOCK_CLERK");

    private String resolveWorkerRole(String requestedRole) {
        if (requestedRole == null || requestedRole.isBlank()) {
            return "ROLE_USER";
        }
        if ("ROLE_TENANT_ADMIN".equals(requestedRole)) {
            throw new BadRequestException("Admin role cannot be self-assigned");
        }
        if (!WORKER_ROLES.contains(requestedRole)) {
            throw new BadRequestException("Unknown role: " + requestedRole);
        }
        return requestedRole;
    }

    private AuthResponse buildAuthResponse(String username, String tenantId, boolean asymmetric) {
        List<String> permissions = authorizationRepository.findPermissionsByUsernameAndTenant(username, tenantId);
        List<String> roles = authorizationRepository.findRolesByUsernameAndTenant(username, tenantId);

        JwtClaimsSet claimsSet = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(username)
                .claim("tenant_id", tenantId)
                .claim("roles", roles)
                .claim("permissions", permissions)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        String token = asymmetric ? encodeAsymmetric(claimsSet) : encodeSymmetric(claimsSet);
        return new AuthResponse(username, tenantId, roles, permissions, "Bearer", token);
    }

    private String encodeSymmetric(JwtClaimsSet claimsSet) {
        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();
        NimbusJwtEncoder encoder = new NimbusJwtEncoder(
                new ImmutableSecret<>(secretKey.getBytes(StandardCharsets.UTF_8))
        );
        return encoder.encode(JwtEncoderParameters.from(jwsHeader, claimsSet)).getTokenValue();
    }

    private String encodeAsymmetric(JwtClaimsSet claimsSet) {
        JwsHeader jwsHeader = JwsHeader.with(SignatureAlgorithm.RS256)
                .keyId(keyManager.getRsaKey().getKeyID())
                .build();
        NimbusJwtEncoder encoder = new NimbusJwtEncoder(
                new ImmutableJWKSet<>(new JWKSet(keyManager.getRsaKey()))
        );
        return encoder.encode(JwtEncoderParameters.from(jwsHeader, claimsSet)).getTokenValue();
    }
}
