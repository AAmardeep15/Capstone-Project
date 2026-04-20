package com.fincrime.detection.enums;

/**
 * Identifies which fraud rule triggered a flag on a transaction.
 */
public enum FraudRuleType {
    HIGH_AMOUNT,             // Transaction exceeds monetary threshold
    RAPID_TRANSACTIONS,      // Multiple txns in a short time window
    UNUSUAL_LOCATION,        // Sender location changed drastically
    BLACKLISTED_ACCOUNT,     // Involves a known blacklisted account
    MULTIPLE_RULES           // Two or more rules triggered simultaneously
}
