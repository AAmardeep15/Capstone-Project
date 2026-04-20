package com.fincrime.detection.controller;

import com.fincrime.detection.dto.request.BlacklistRequest;
import com.fincrime.detection.dto.response.ApiResponse;
import com.fincrime.detection.dto.response.DashboardStatsResponse;
import com.fincrime.detection.dto.response.FraudFlagResponse;
import com.fincrime.detection.service.FraudDetectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Fraud detection REST endpoints.
 * - GET  /api/fraud/flags               → all flags (ADMIN)
 * - GET  /api/fraud/flags/{txnId}       → flags for a transaction
 * - PATCH /api/fraud/flags/{id}/review  → mark a flag as reviewed (ADMIN)
 * - POST  /api/fraud/blacklist          → blacklist account (ADMIN)
 * - DELETE /api/fraud/blacklist/{acct}  → remove from blacklist (ADMIN)
 * - GET  /api/fraud/blacklist           → list blacklisted accounts (ADMIN)
 * - GET  /api/fraud/dashboard           → analytics stats (ADMIN)
 */
@RestController
@RequestMapping("/fraud")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Fraud Detection", description = "Fraud flags, blacklist, and analytics")
public class FraudController {

    private final FraudDetectionService fraudDetectionService;

    @GetMapping("/flags")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all fraud flags (Admin only)")
    public ResponseEntity<ApiResponse<List<FraudFlagResponse>>> getAllFlags() {
        return ResponseEntity.ok(ApiResponse.success("Fraud flags retrieved",
            fraudDetectionService.getAllFraudFlags()));
    }

    @GetMapping("/flags/transaction/{transactionId}")
    @Operation(summary = "Get fraud flags for a specific transaction")
    public ResponseEntity<ApiResponse<List<FraudFlagResponse>>> getFlagsByTransaction(
            @PathVariable Long transactionId) {
        return ResponseEntity.ok(ApiResponse.success("Flags for transaction",
            fraudDetectionService.getFraudFlagsByTransaction(transactionId)));
    }

    @PatchMapping("/flags/{flagId}/review")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Mark a fraud flag as reviewed (Admin only)")
    public ResponseEntity<ApiResponse<Void>> reviewFlag(
            @PathVariable Long flagId,
            @RequestParam(required = false, defaultValue = "") String notes) {
        fraudDetectionService.reviewFraudFlag(flagId, notes);
        return ResponseEntity.ok(ApiResponse.success("Flag reviewed successfully", null));
    }

    @PostMapping("/blacklist")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Add an account to the blacklist (Admin only)")
    public ResponseEntity<ApiResponse<Void>> addToBlacklist(
            @Valid @RequestBody BlacklistRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        fraudDetectionService.addToBlacklist(request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Account blacklisted", null));
    }

    @DeleteMapping("/blacklist/{accountNumber}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remove an account from the blacklist (Admin only)")
    public ResponseEntity<ApiResponse<Void>> removeFromBlacklist(
            @PathVariable String accountNumber) {
        fraudDetectionService.removeFromBlacklist(accountNumber);
        return ResponseEntity.ok(ApiResponse.success("Account removed from blacklist", null));
    }

    @GetMapping("/blacklist")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all blacklisted account numbers (Admin only)")
    public ResponseEntity<ApiResponse<List<String>>> getBlacklist() {
        return ResponseEntity.ok(ApiResponse.success("Blacklisted accounts",
            fraudDetectionService.getBlacklistedAccounts()));
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get admin dashboard analytics stats (Admin only)")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboardStats() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard stats",
            fraudDetectionService.getDashboardStats()));
    }
}
