package com.ssk.auth.service;

import com.ssk.auth.dto.AuthResponse;
import com.ssk.auth.dto.RegisterRequest;

import java.util.Map;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(String username, String tenantId, String password, boolean asymmetric);

    Map<String, Object> getPublicCerts();
}
