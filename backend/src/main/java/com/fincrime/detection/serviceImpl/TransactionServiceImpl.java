package com.fincrime.detection.serviceImpl;

import com.fincrime.detection.dto.request.TransactionRequest;
import com.fincrime.detection.dto.response.FraudFlagResponse;
import com.fincrime.detection.dto.response.TransactionResponse;
import com.fincrime.detection.entity.Transaction;
import com.fincrime.detection.entity.User;
import com.fincrime.detection.enums.TransactionStatus;
// uses com.fincrime.detection.exception.IllegalArgumentException (declared in exception package)
import com.fincrime.detection.exception.ResourceNotFoundException;
import com.fincrime.detection.repository.TransactionRepository;
import com.fincrime.detection.repository.UserRepository;
import com.fincrime.detection.service.FraudDetectionService;
import com.fincrime.detection.service.TransactionService;
import com.fincrime.detection.util.AccountUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles the full transaction lifecycle:
 * create → persist → trigger fraud engine → return result.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final FraudDetectionService fraudDetectionService;

    // ─── Create ───────────────────────────────────────────────────────────────

    @Override
    public TransactionResponse createTransaction(TransactionRequest request, String senderEmail) {
        // Resolve sender from authenticated user's email
        User sender = userRepository.findByEmail(senderEmail)
            .orElseThrow(() -> new ResourceNotFoundException("Sender not found: " + senderEmail));

        // Resolve receiver by account number
        User receiver = userRepository.findByAccountNumber(request.getReceiverAccountNumber())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Receiver account not found: " + request.getReceiverAccountNumber()));

        // Guard: can't send money to yourself
        if (sender.getId().equals(receiver.getId())) {
            throw new IllegalArgumentException("Cannot transfer to your own account");
        }

        // Build transaction entity
        Transaction transaction = Transaction.builder()
            .referenceId(AccountUtils.generateReferenceId())
            .amount(request.getAmount())
            .type(request.getType())
            .description(request.getDescription())
            .senderLocation(request.getSenderLocation())
            .senderLatitude(request.getSenderLatitude())
            .senderLongitude(request.getSenderLongitude())
            .timestamp(request.getTimestamp() != null ? request.getTimestamp() : LocalDateTime.now())
            .sender(sender)
            .receiver(receiver)
            .status(TransactionStatus.NORMAL)
            .build();

        // Persist first so fraud engine can query recent transactions
        Transaction saved = transactionRepository.save(transaction);

        // Run fraud detection engine asynchronously inline
        fraudDetectionService.analyzeTransaction(saved);

        // Re-save with updated status
        Transaction finalTxn = transactionRepository.save(saved);

        log.info("Transaction {} created: {} → {} (₹{}) [{}]",
            finalTxn.getReferenceId(),
            sender.getAccountNumber(),
            receiver.getAccountNumber(),
            finalTxn.getAmount(),
            finalTxn.getStatus());

        return toResponse(finalTxn);
    }

    // ─── Read Operations ──────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByUser(Long userId) {
        return transactionRepository.findAllByUserId(userId).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getMyTransactions(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return getTransactionsByUser(user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getTransactionById(Long id) {
        return toResponse(transactionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Transaction", id)));
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getTransactionByReference(String referenceId) {
        return toResponse(transactionRepository.findByReferenceId(referenceId)
            .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + referenceId)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByStatus(TransactionStatus status) {
        return transactionRepository.findByStatus(status).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getSuspiciousTransactions() {
        return transactionRepository.findAllSuspiciousTransactions().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    // ─── Mapper ───────────────────────────────────────────────────────────────

    private TransactionResponse toResponse(Transaction t) {
        List<FraudFlagResponse> flags = fraudDetectionService.getFraudFlagsByTransaction(t.getId());

        return TransactionResponse.builder()
            .id(t.getId())
            .referenceId(t.getReferenceId())
            .amount(t.getAmount())
            .type(t.getType())
            .status(t.getStatus())
            .description(t.getDescription())
            .senderLocation(t.getSenderLocation())
            .senderId(t.getSender().getId())
            .senderName(t.getSender().getFullName())
            .senderAccountNumber(t.getSender().getAccountNumber())
            .receiverId(t.getReceiver().getId())
            .receiverName(t.getReceiver().getFullName())
            .receiverAccountNumber(t.getReceiver().getAccountNumber())
            .timestamp(t.getTimestamp())
            .createdAt(t.getCreatedAt())
            .fraudFlags(flags)
            .build();
    }
}
