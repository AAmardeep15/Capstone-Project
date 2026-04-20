package com.fincrime.detection.service;

import com.fincrime.detection.dto.request.TransactionRequest;
import com.fincrime.detection.dto.response.TransactionResponse;
import com.fincrime.detection.enums.TransactionStatus;

import java.util.List;

/**
 * Transaction management service contract.
 */
public interface TransactionService {
    TransactionResponse createTransaction(TransactionRequest request, String senderEmail);
    List<TransactionResponse> getAllTransactions();
    List<TransactionResponse> getTransactionsByUser(Long userId);
    List<TransactionResponse> getMyTransactions(String email);
    TransactionResponse getTransactionById(Long id);
    TransactionResponse getTransactionByReference(String referenceId);
    List<TransactionResponse> getTransactionsByStatus(TransactionStatus status);
    List<TransactionResponse> getSuspiciousTransactions();
}
