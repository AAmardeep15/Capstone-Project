package com.fincrime.detection.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO for adding an account to the blacklist.
 */
@Data
public class BlacklistRequest {

    @NotBlank(message = "Account number is required")
    private String accountNumber;

    private String reason;
}
