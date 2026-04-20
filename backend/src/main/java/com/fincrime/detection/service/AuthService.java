package com.fincrime.detection.service;

import com.fincrime.detection.dto.request.LoginRequest;
import com.fincrime.detection.dto.request.RegisterRequest;
import com.fincrime.detection.dto.response.AuthResponse;

/**
 * Authentication service contract for registration and login.
 */
public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
