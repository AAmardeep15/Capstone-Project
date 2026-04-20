package com.fincrime.detection.controller;

import com.fincrime.detection.dto.request.TransactionRequest;
import com.fincrime.detection.dto.response.ApiResponse;
import com.fincrime.detection.dto.response.TransactionResponse;
import com.fincrime.detection.enums.TransactionStatus;
import com.fincrime.detection.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Transaction REST endpoints.
 * - POST /api/transactions              → create new transaction (triggers fraud engine)
 * - GET  /api/transactions              → all transactions (ADMIN)
 * - GET  /api/transactions/my           → authenticated user's transactions
 * - GET  /api/transactions/{id}         → single transaction
 * - GET  /api/transactions/user/{userId}→ user's transactions (ADMIN)
 * - GET  /api/transactions/suspicious   → all flagged transactions (ADMIN)
 * - GET  /api/transactions/status/{status} → filter by status
 * - GET  /api/transactions/ref/{ref}    → lookup by reference ID
 */
@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Transactions", description = "Transaction lifecycle management")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    @Operation(summary = "Create a new transaction (fraud engine runs automatically)")
    public ResponseEntity<ApiResponse<TransactionResponse>> createTransaction(
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        TransactionResponse response = transactionService
            .createTransaction(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Transaction processed", response));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all transactions (Admin only)")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getAllTransactions() {
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved",
            transactionService.getAllTransactions()));
    }

    @GetMapping("/my")
    @Operation(summary = "Get authenticated user's transaction history")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getMyTransactions(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success("My transactions",
            transactionService.getMyTransactions(userDetails.getUsername())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionById(
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Transaction retrieved",
            transactionService.getTransactionById(id)));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all transactions for a specific user (Admin only)")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactionsByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success("User transactions",
            transactionService.getTransactionsByUser(userId)));
    }

    @GetMapping("/suspicious")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all suspicious/high-risk transactions (Admin only)")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getSuspiciousTransactions() {
        return ResponseEntity.ok(ApiResponse.success("Suspicious transactions",
            transactionService.getSuspiciousTransactions()));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Filter transactions by fraud status")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getByStatus(
            @PathVariable TransactionStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Transactions by status",
            transactionService.getTransactionsByStatus(status)));
    }

    @GetMapping("/ref/{referenceId}")
    @Operation(summary = "Look up a transaction by reference ID")
    public ResponseEntity<ApiResponse<TransactionResponse>> getByReference(
            @PathVariable String referenceId) {
        return ResponseEntity.ok(ApiResponse.success("Transaction found",
            transactionService.getTransactionByReference(referenceId)));
    }
}
