package com.fincrime.detection.dto.request;

import com.fincrime.detection.enums.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for creating a new transaction.
 * The fraud engine runs automatically after validation.
 */
@Data
public class TransactionRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Receiver account number is required")
    private String receiverAccountNumber;

    @NotNull(message = "Transaction type is required")
    private TransactionType type;

    private String description;

    /** Optional: current location of the sender for location-based fraud check */
    private String senderLocation;
    private Double senderLatitude;
    private Double senderLongitude;

    /** If null, server uses current timestamp */
    private LocalDateTime timestamp;
}
