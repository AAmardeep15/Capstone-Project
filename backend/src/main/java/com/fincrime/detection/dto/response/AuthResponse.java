package com.fincrime.detection.dto.response;

import com.fincrime.detection.enums.Role;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO returned to the client after authentication (login/register).
 */
@Data
@Builder
public class AuthResponse {
    private String accessToken;
    private String tokenType;
    private Long expiresIn;
    private Long userId;
    private String email;
    private String fullName;
    private String accountNumber;
    private Role role;
    private LocalDateTime issuedAt;
}
