package com.fincrime.detection.serviceImpl;

import com.fincrime.detection.dto.request.BlacklistRequest;
import com.fincrime.detection.dto.response.DashboardStatsResponse;
import com.fincrime.detection.dto.response.FraudFlagResponse;
import com.fincrime.detection.entity.BlacklistedAccount;
import com.fincrime.detection.entity.FraudFlag;
import com.fincrime.detection.entity.Transaction;
import com.fincrime.detection.enums.FraudRuleType;
import com.fincrime.detection.enums.TransactionStatus;
import com.fincrime.detection.exception.ResourceNotFoundException;
import com.fincrime.detection.repository.BlacklistedAccountRepository;
import com.fincrime.detection.repository.FraudFlagRepository;
import com.fincrime.detection.repository.TransactionRepository;
import com.fincrime.detection.repository.UserRepository;
import com.fincrime.detection.service.FraudDetectionService;
import com.fincrime.detection.util.AccountUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │           FRAUD DETECTION ENGINE  (Rule-Based)              │
 * │                                                             │
 * │  Rules evaluated per transaction:                           │
 * │  1. HIGH_AMOUNT       – amount > configurable threshold     │
 * │  2. RAPID_TRANSACTIONS – N txns by same sender in M mins    │
 * │  3. UNUSUAL_LOCATION  – Haversine distance > threshold km   │
 * │  4. BLACKLISTED_ACCOUNT – sender or receiver is blacklisted │
 * │                                                             │
 * │  Risk Scoring:                                              │
 * │    0 rules  → NORMAL                                        │
 * │    1 rule   → SUSPICIOUS                                    │
 * │   2+ rules  → HIGH_RISK                                     │
 * └─────────────────────────────────────────────────────────────┘
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FraudDetectionServiceImpl implements FraudDetectionService {

    private final FraudFlagRepository fraudFlagRepository;
    private final TransactionRepository transactionRepository;
    private final BlacklistedAccountRepository blacklistedAccountRepository;
    private final UserRepository userRepository;

    // ─── Configurable Thresholds (from application.yml) ──────────────────────

    @Value("${fraud.rules.high-risk-threshold:100000}")
    private BigDecimal highRiskThreshold;

    @Value("${fraud.rules.rapid-transaction-count:5}")
    private int rapidTransactionCount;

    @Value("${fraud.rules.rapid-transaction-window-minutes:1}")
    private int rapidTransactionWindowMinutes;

    @Value("${fraud.rules.location-change-threshold-km:500.0}")
    private double locationChangeThresholdKm;

    // ─── Core Analysis Pipeline ───────────────────────────────────────────────

    @Override
    public void analyzeTransaction(Transaction transaction) {
        log.info("Running fraud analysis on transaction: {}", transaction.getReferenceId());

        List<FraudFlag> flags = new ArrayList<>();

        // Rule 1: High Amount
        checkHighAmount(transaction, flags);

        // Rule 2: Rapid Transactions
        checkRapidTransactions(transaction, flags);

        // Rule 3: Unusual Location
        checkUnusualLocation(transaction, flags);

        // Rule 4: Blacklisted Account
        checkBlacklistedAccount(transaction, flags);

        // Determine risk level based on flag count
        TransactionStatus status = determineRiskLevel(flags);
        transaction.setStatus(status);

        // Persist all flags
        if (!flags.isEmpty()) {
            flags.forEach(f -> f.setTransaction(transaction));
            fraudFlagRepository.saveAll(flags);
            log.warn("Transaction {} flagged as {} with {} rule(s) triggered",
                transaction.getReferenceId(), status, flags.size());
        } else {
            log.debug("Transaction {} passed all fraud checks — NORMAL", transaction.getReferenceId());
        }
    }

    // ─── Rule 1: High Amount ──────────────────────────────────────────────────

    private void checkHighAmount(Transaction transaction, List<FraudFlag> flags) {
        if (transaction.getAmount().compareTo(highRiskThreshold) > 0) {
            flags.add(FraudFlag.builder()
                .ruleType(FraudRuleType.HIGH_AMOUNT)
                .description(String.format(
                    "Transaction amount ₹%.2f exceeds the high-risk threshold of ₹%.2f",
                    transaction.getAmount(), highRiskThreshold))
                .riskLevel(TransactionStatus.SUSPICIOUS)
                .reviewed(false)
                .build());
            log.debug("HIGH_AMOUNT rule triggered for txn {}", transaction.getReferenceId());
        }
    }

    // ─── Rule 2: Rapid Transactions ───────────────────────────────────────────

    private void checkRapidTransactions(Transaction transaction, List<FraudFlag> flags) {
        LocalDateTime windowStart = transaction.getTimestamp()
            .minusMinutes(rapidTransactionWindowMinutes);
        LocalDateTime windowEnd = transaction.getTimestamp();

        List<Transaction> recentTxns = transactionRepository
            .findBySenderIdAndTimestampBetween(
                transaction.getSender().getId(), windowStart, windowEnd
            );

        // We already include the current txn via the repository, so > count-1
        if (recentTxns.size() >= rapidTransactionCount) {
            flags.add(FraudFlag.builder()
                .ruleType(FraudRuleType.RAPID_TRANSACTIONS)
                .description(String.format(
                    "%d transactions detected from account %s within %d minute(s)",
                    recentTxns.size(),
                    transaction.getSender().getAccountNumber(),
                    rapidTransactionWindowMinutes))
                .riskLevel(TransactionStatus.HIGH_RISK)
                .reviewed(false)
                .build());
            log.debug("RAPID_TRANSACTIONS rule triggered for sender: {}",
                transaction.getSender().getAccountNumber());
        }
    }

    // ─── Rule 3: Unusual Location ─────────────────────────────────────────────

    private void checkUnusualLocation(Transaction transaction, List<FraudFlag> flags) {
        // Only run if both the transaction location AND user's registered location are available
        if (transaction.getSenderLatitude() == null || transaction.getSenderLongitude() == null) return;
        if (transaction.getSender().getLatitude() == null || transaction.getSender().getLongitude() == null) return;

        double distanceKm = AccountUtils.calculateDistanceKm(
            transaction.getSender().getLatitude(),
            transaction.getSender().getLongitude(),
            transaction.getSenderLatitude(),
            transaction.getSenderLongitude()
        );

        if (distanceKm > locationChangeThresholdKm) {
            flags.add(FraudFlag.builder()
                .ruleType(FraudRuleType.UNUSUAL_LOCATION)
                .description(String.format(
                    "Transaction initiated %.1f km away from user's registered location " +
                    "(threshold: %.1f km). Registered: [%.4f, %.4f], Current: [%.4f, %.4f]",
                    distanceKm, locationChangeThresholdKm,
                    transaction.getSender().getLatitude(),
                    transaction.getSender().getLongitude(),
                    transaction.getSenderLatitude(),
                    transaction.getSenderLongitude()))
                .riskLevel(TransactionStatus.SUSPICIOUS)
                .reviewed(false)
                .build());
            log.debug("UNUSUAL_LOCATION rule triggered: {:.1f} km from home location", distanceKm);
        }
    }

    // ─── Rule 4: Blacklisted Account ─────────────────────────────────────────

    private void checkBlacklistedAccount(Transaction transaction, List<FraudFlag> flags) {
        boolean senderBlacklisted = transaction.getSender().getBlacklisted() ||
            blacklistedAccountRepository.existsByAccountNumberAndActiveTrue(
                transaction.getSender().getAccountNumber());

        boolean receiverBlacklisted = transaction.getReceiver().getBlacklisted() ||
            blacklistedAccountRepository.existsByAccountNumberAndActiveTrue(
                transaction.getReceiver().getAccountNumber());

        if (senderBlacklisted || receiverBlacklisted) {
            String involved = senderBlacklisted
                ? "Sender (" + transaction.getSender().getAccountNumber() + ")"
                : "Receiver (" + transaction.getReceiver().getAccountNumber() + ")";

            flags.add(FraudFlag.builder()
                .ruleType(FraudRuleType.BLACKLISTED_ACCOUNT)
                .description(involved + " is on the financial crime blacklist")
                .riskLevel(TransactionStatus.HIGH_RISK)
                .reviewed(false)
                .build());
            log.warn("BLACKLISTED_ACCOUNT rule triggered: {}", involved);
        }
    }

    // ─── Risk Scoring ─────────────────────────────────────────────────────────

    private TransactionStatus determineRiskLevel(List<FraudFlag> flags) {
        if (flags.isEmpty()) return TransactionStatus.NORMAL;

        // If any flag is HIGH_RISK or 2+ flags triggered → HIGH_RISK
        boolean hasHighRisk = flags.stream()
            .anyMatch(f -> f.getRiskLevel() == TransactionStatus.HIGH_RISK);

        if (hasHighRisk || flags.size() >= 2) {
            // Upgrade all flag levels to HIGH_RISK for consistency
            flags.forEach(f -> f.setRiskLevel(TransactionStatus.HIGH_RISK));
            return TransactionStatus.HIGH_RISK;
        }

        return TransactionStatus.SUSPICIOUS;
    }

    // ─── Fraud Flag CRUD ──────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<FraudFlagResponse> getAllFraudFlags() {
        return fraudFlagRepository.findAllOrderByFlaggedAtDesc().stream()
            .map(this::toFlagResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FraudFlagResponse> getFraudFlagsByTransaction(Long transactionId) {
        return fraudFlagRepository.findByTransactionId(transactionId).stream()
            .map(this::toFlagResponse)
            .collect(Collectors.toList());
    }

    @Override
    public void reviewFraudFlag(Long flagId, String notes) {
        FraudFlag flag = fraudFlagRepository.findById(flagId)
            .orElseThrow(() -> new ResourceNotFoundException("Fraud flag not found: " + flagId));
        flag.setReviewed(true);
        flag.setReviewNotes(notes);
        flag.setReviewedAt(LocalDateTime.now());
        fraudFlagRepository.save(flag);
        log.info("Fraud flag {} reviewed", flagId);
    }

    // ─── Blacklist Management ─────────────────────────────────────────────────

    @Override
    public void addToBlacklist(BlacklistRequest request, String adminEmail) {
        blacklistedAccountRepository.findByAccountNumber(request.getAccountNumber())
            .ifPresentOrElse(
                existing -> {
                    existing.setActive(true);
                    existing.setReason(request.getReason());
                    blacklistedAccountRepository.save(existing);
                },
                () -> blacklistedAccountRepository.save(
                    BlacklistedAccount.builder()
                        .accountNumber(request.getAccountNumber())
                        .reason(request.getReason())
                        .blacklistedBy(adminEmail)
                        .active(true)
                        .build()
                )
            );

        // Also flag the user entity if they exist
        userRepository.findByAccountNumber(request.getAccountNumber())
            .ifPresent(user -> {
                user.setBlacklisted(true);
                userRepository.save(user);
            });

        log.info("Account blacklisted: {} by {}", request.getAccountNumber(), adminEmail);
    }

    @Override
    public void removeFromBlacklist(String accountNumber) {
        blacklistedAccountRepository.findByAccountNumber(accountNumber)
            .ifPresent(acc -> {
                acc.setActive(false);
                blacklistedAccountRepository.save(acc);
            });

        userRepository.findByAccountNumber(accountNumber)
            .ifPresent(user -> {
                user.setBlacklisted(false);
                userRepository.save(user);
            });

        log.info("Account removed from blacklist: {}", accountNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getBlacklistedAccounts() {
        return blacklistedAccountRepository.findByActiveTrue().stream()
            .map(BlacklistedAccount::getAccountNumber)
            .collect(Collectors.toList());
    }

    // ─── Dashboard Statistics ─────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats() {
        long totalTxns = transactionRepository.count();
        long normalTxns = transactionRepository.countByStatus(TransactionStatus.NORMAL);
        long suspiciousTxns = transactionRepository.countByStatus(TransactionStatus.SUSPICIOUS);
        long highRiskTxns = transactionRepository.countByStatus(TransactionStatus.HIGH_RISK);

        BigDecimal totalVolume = transactionRepository.sumAmountBetween(
            LocalDateTime.now().minusYears(10), LocalDateTime.now()
        );

        long totalFlags = fraudFlagRepository.count();
        long unreviewedFlags = fraudFlagRepository.countByReviewedFalse();

        // Aggregate flags by rule type
        Map<String, Long> flagsByRule = new HashMap<>();
        fraudFlagRepository.countByRuleTypeGrouped()
            .forEach(row -> flagsByRule.put(row[0].toString(), (Long) row[1]));

        long highValueCount = transactionRepository.countHighValueTransactions(highRiskThreshold);

        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        long txnsLast7 = transactionRepository
            .findByTimestampBetween(sevenDaysAgo, LocalDateTime.now()).size();

        long flagsLast7 = fraudFlagRepository.findAllOrderByFlaggedAtDesc().stream()
            .filter(f -> f.getFlaggedAt().isAfter(sevenDaysAgo))
            .count();

        return DashboardStatsResponse.builder()
            .totalUsers(userRepository.count())
            .totalAdmins(userRepository.countByRole(com.fincrime.detection.enums.Role.ROLE_ADMIN))
            .blacklistedUsers(userRepository.findByBlacklisted(true).size())
            .totalTransactions(totalTxns)
            .normalTransactions(normalTxns)
            .suspiciousTransactions(suspiciousTxns)
            .highRiskTransactions(highRiskTxns)
            .totalTransactionVolume(totalVolume)
            .totalFraudFlags(totalFlags)
            .unreviewedFlags(unreviewedFlags)
            .flagsByRuleType(flagsByRule)
            .highValueTransactionCount(highValueCount)
            .transactionsLast7Days(txnsLast7)
            .fraudFlagsLast7Days(flagsLast7)
            .build();
    }

    // ─── Mapper ───────────────────────────────────────────────────────────────

    private FraudFlagResponse toFlagResponse(FraudFlag flag) {
        return FraudFlagResponse.builder()
            .id(flag.getId())
            .transactionId(flag.getTransaction().getId())
            .referenceId(flag.getTransaction().getReferenceId())
            .ruleType(flag.getRuleType())
            .description(flag.getDescription())
            .riskLevel(flag.getRiskLevel())
            .reviewed(flag.getReviewed())
            .reviewNotes(flag.getReviewNotes())
            .reviewedAt(flag.getReviewedAt())
            .flaggedAt(flag.getFlaggedAt())
            .build();
    }
}
