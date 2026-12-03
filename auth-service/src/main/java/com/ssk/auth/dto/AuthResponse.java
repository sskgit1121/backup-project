package com.ssk.auth.dto;

import java.util.List;

public record AuthResponse(
        String username,
        String tenantId,
        List<String> roles,
        List<String> permissions,
        String tokenType,
        String accessToken
) {
}
