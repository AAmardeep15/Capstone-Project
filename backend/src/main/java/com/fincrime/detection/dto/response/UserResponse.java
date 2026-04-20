package com.fincrime.detection.dto.response;

import com.fincrime.detection.enums.Role;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Public-safe user DTO (no password exposed).
 */
@Data
@Builder
public class UserResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String accountNumber;
    private String location;
    private String phoneNumber;
    private Double latitude;
    private Double longitude;
    private Role role;
    private Boolean blacklisted;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
