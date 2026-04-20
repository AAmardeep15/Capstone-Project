package com.fincrime.detection.dto.response;

import com.fincrime.detection.enums.FraudRuleType;
import com.fincrime.detection.enums.TransactionStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO encapsulating a single fraud rule violation.
 */
@Data
@Builder
public class FraudFlagResponse {
    private Long id;
    private Long transactionId;
    private String referenceId;
    private FraudRuleType ruleType;
    private String description;
    private TransactionStatus riskLevel;
    private Boolean reviewed;
    private String reviewNotes;
    private LocalDateTime reviewedAt;
    private LocalDateTime flaggedAt;
}
