package com.fincrime.detection.enums;

/**
 * Fraud risk classification for each transaction.
 * NORMAL      - No suspicious patterns detected.
 * SUSPICIOUS  - One or more soft fraud indicators triggered.
 * HIGH_RISK   - Multiple fraud rules matched; immediate review required.
 */
public enum TransactionStatus {
    NORMAL,
    SUSPICIOUS,
    HIGH_RISK
}
