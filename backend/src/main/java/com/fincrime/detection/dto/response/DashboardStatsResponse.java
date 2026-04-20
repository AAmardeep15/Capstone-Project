package com.fincrime.detection.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Aggregated stats for the admin analytics dashboard.
 */
@Data
@Builder
public class DashboardStatsResponse {

    // User stats
    private long totalUsers;
    private long totalAdmins;
    private long blacklistedUsers;

    // Transaction stats
    private long totalTransactions;
    private long normalTransactions;
    private long suspiciousTransactions;
    private long highRiskTransactions;
    private BigDecimal totalTransactionVolume;

    // Fraud stats
    private long totalFraudFlags;
    private long unreviewedFlags;
    private Map<String, Long> flagsByRuleType;

    // High value
    private long highValueTransactionCount;

    // Recent period overview (last 7 days)
    private long transactionsLast7Days;
    private long fraudFlagsLast7Days;
}
