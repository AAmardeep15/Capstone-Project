package com.fincrime.detection;

import com.fincrime.detection.dto.request.TransactionRequest;
import com.fincrime.detection.entity.Transaction;
import com.fincrime.detection.entity.User;
import com.fincrime.detection.enums.FraudRuleType;
import com.fincrime.detection.enums.TransactionStatus;
import com.fincrime.detection.enums.TransactionType;
import com.fincrime.detection.repository.BlacklistedAccountRepository;
import com.fincrime.detection.repository.FraudFlagRepository;
import com.fincrime.detection.repository.TransactionRepository;
import com.fincrime.detection.repository.UserRepository;
import com.fincrime.detection.serviceImpl.FraudDetectionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the Fraud Detection Engine.
 * Each test validates a single fraud rule in isolation using Mockito.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Fraud Detection Engine — Unit Tests")
class FraudDetectionEngineTest {

    @Mock private FraudFlagRepository fraudFlagRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private BlacklistedAccountRepository blacklistedAccountRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private FraudDetectionServiceImpl fraudDetectionService;

    private User sender;
    private User receiver;
    private Transaction transaction;

    @BeforeEach
    void setUp() {
        // Inject configurable thresholds via reflection
        ReflectionTestUtils.setField(fraudDetectionService, "highRiskThreshold", new BigDecimal("100000"));
        ReflectionTestUtils.setField(fraudDetectionService, "rapidTransactionCount", 5);
        ReflectionTestUtils.setField(fraudDetectionService, "rapidTransactionWindowMinutes", 1);
        ReflectionTestUtils.setField(fraudDetectionService, "locationChangeThresholdKm", 500.0);

        sender = User.builder()
            .id(1L).firstName("Arjun").lastName("Sharma")
            .email("arjun@demo.com").accountNumber("AC100000000001")
            .latitude(28.6139).longitude(77.2090)
            .blacklisted(false).active(true)
            .build();

        receiver = User.builder()
            .id(2L).firstName("Priya").lastName("Patel")
            .email("priya@demo.com").accountNumber("AC100000000002")
            .blacklisted(false).active(true)
            .build();

        transaction = Transaction.builder()
            .id(1L).referenceId("TXN-TEST001")
            .sender(sender).receiver(receiver)
            .amount(new BigDecimal("50000"))
            .type(TransactionType.TRANSFER)
            .timestamp(LocalDateTime.now())
            .status(TransactionStatus.NORMAL)
            .build();
    }

    // ─── Rule 1: High Amount ──────────────────────────────────────────────────

    @Test
    @DisplayName("Rule 1 — Amount below threshold: transaction should be NORMAL")
    void whenAmountBelowThreshold_thenNormal() {
        transaction.setAmount(new BigDecimal("50000"));
        when(transactionRepository.findBySenderIdAndTimestampBetween(anyLong(), any(), any()))
            .thenReturn(Collections.emptyList());
        when(blacklistedAccountRepository.existsByAccountNumberAndActiveTrue(anyString()))
            .thenReturn(false);

        fraudDetectionService.analyzeTransaction(transaction);

        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.NORMAL);
        verify(fraudFlagRepository, never()).saveAll(anyList());
    }

    @Test
    @DisplayName("Rule 1 — Amount above threshold: transaction should be SUSPICIOUS")
    void whenAmountAboveThreshold_thenSuspicious() {
        transaction.setAmount(new BigDecimal("200000"));
        when(transactionRepository.findBySenderIdAndTimestampBetween(anyLong(), any(), any()))
            .thenReturn(Collections.emptyList());
        when(blacklistedAccountRepository.existsByAccountNumberAndActiveTrue(anyString()))
            .thenReturn(false);

        fraudDetectionService.analyzeTransaction(transaction);

        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.SUSPICIOUS);
        verify(fraudFlagRepository).saveAll(argThat(flags ->
            ((List<?>) flags).size() == 1
        ));
    }

    // ─── Rule 2: Rapid Transactions ───────────────────────────────────────────

    @Test
    @DisplayName("Rule 2 — 5 rapid transactions: should be flagged HIGH_RISK")
    void whenRapidTransactions_thenHighRisk() {
        // Create 5 existing recent transactions
        List<Transaction> recentTxns = List.of(
            transaction, transaction, transaction, transaction, transaction
        );
        when(transactionRepository.findBySenderIdAndTimestampBetween(anyLong(), any(), any()))
            .thenReturn(recentTxns);
        when(blacklistedAccountRepository.existsByAccountNumberAndActiveTrue(anyString()))
            .thenReturn(false);

        fraudDetectionService.analyzeTransaction(transaction);

        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.HIGH_RISK);
    }

    // ─── Rule 4: Blacklisted Account ─────────────────────────────────────────

    @Test
    @DisplayName("Rule 4 — Transaction with blacklisted receiver: should be HIGH_RISK")
    void whenReceiverBlacklisted_thenHighRisk() {
        receiver.setBlacklisted(true);
        when(transactionRepository.findBySenderIdAndTimestampBetween(anyLong(), any(), any()))
            .thenReturn(Collections.emptyList());
        when(blacklistedAccountRepository.existsByAccountNumberAndActiveTrue(anyString()))
            .thenReturn(false);

        fraudDetectionService.analyzeTransaction(transaction);

        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.HIGH_RISK);
    }

    // ─── Rule 3: Unusual Location ─────────────────────────────────────────────

    @Test
    @DisplayName("Rule 3 — Transaction from distant location: should be SUSPICIOUS")
    void whenUnusualLocation_thenSuspicious() {
        // Sender at Delhi (28.6, 77.2), transaction from Bangalore (12.9, 77.6) — ~1740 km
        transaction.setSenderLatitude(12.9716);
        transaction.setSenderLongitude(77.5946);

        when(transactionRepository.findBySenderIdAndTimestampBetween(anyLong(), any(), any()))
            .thenReturn(Collections.emptyList());
        when(blacklistedAccountRepository.existsByAccountNumberAndActiveTrue(anyString()))
            .thenReturn(false);

        fraudDetectionService.analyzeTransaction(transaction);

        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.SUSPICIOUS);
    }

    // ─── Multiple Rules ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Multiple rules triggered — result must be HIGH_RISK")
    void whenMultipleRulesTriggered_thenHighRisk() {
        transaction.setAmount(new BigDecimal("500000")); // HIGH_AMOUNT
        receiver.setBlacklisted(true);                   // BLACKLISTED

        when(transactionRepository.findBySenderIdAndTimestampBetween(anyLong(), any(), any()))
            .thenReturn(Collections.emptyList());
        when(blacklistedAccountRepository.existsByAccountNumberAndActiveTrue(anyString()))
            .thenReturn(false);

        fraudDetectionService.analyzeTransaction(transaction);

        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.HIGH_RISK);
    }
}
