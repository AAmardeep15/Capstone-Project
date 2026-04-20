package com.fincrime.detection.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for updating user profile information.
 * All fields are optional – only populated fields are updated.
 */
@Data
public class UpdateUserRequest {

    @Size(min = 2, max = 50)
    private String firstName;

    @Size(min = 2, max = 50)
    private String lastName;

    @Email
    private String email;

    @Size(max = 100)
    private String location;

    @Size(max = 15)
    private String phoneNumber;

    private Double latitude;
    private Double longitude;
}
