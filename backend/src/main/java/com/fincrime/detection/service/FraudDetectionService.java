package com.fincrime.detection.service;

import com.fincrime.detection.dto.request.BlacklistRequest;
import com.fincrime.detection.dto.response.DashboardStatsResponse;
import com.fincrime.detection.dto.response.FraudFlagResponse;
import com.fincrime.detection.entity.Transaction;

import java.util.List;

/**
 * Fraud detection engine service contract.
 * Applies rule-based logic and manages fraud flags.
 */
public interface FraudDetectionService {

    /**
     * Core method: analyze a transaction against all fraud rules
     * (called automatically after every transaction).
     */
    void analyzeTransaction(Transaction transaction);

    List<FraudFlagResponse> getAllFraudFlags();
    List<FraudFlagResponse> getFraudFlagsByTransaction(Long transactionId);
    void reviewFraudFlag(Long flagId, String notes);
    void addToBlacklist(BlacklistRequest request, String adminEmail);
    void removeFromBlacklist(String accountNumber);
    List<String> getBlacklistedAccounts();
    DashboardStatsResponse getDashboardStats();
}
