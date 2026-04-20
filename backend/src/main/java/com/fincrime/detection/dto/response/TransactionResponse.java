package com.fincrime.detection.dto.response;

import com.fincrime.detection.enums.TransactionStatus;
import com.fincrime.detection.enums.TransactionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Full transaction data returned to clients, including fraud context.
 */
@Data
@Builder
public class TransactionResponse {
    private Long id;
    private String referenceId;
    private BigDecimal amount;
    private TransactionType type;
    private TransactionStatus status;
    private String description;
    private String senderLocation;

    // Sender info
    private Long senderId;
    private String senderName;
    private String senderAccountNumber;

    // Receiver info
    private Long receiverId;
    private String receiverName;
    private String receiverAccountNumber;

    private LocalDateTime timestamp;
    private LocalDateTime createdAt;

    /** Fraud flags raised on this transaction */
    private List<FraudFlagResponse> fraudFlags;
}
