package admin_backend.admin_dashboard.payment_management.dto;

import java.math.BigDecimal;

public record PayoutDetailDto(
        String txId,
        String status,
        // Doctor Info
        String doctorName,
        String doctorContact,
        String specialty,
        BigDecimal walletBalanceBefore,
        BigDecimal walletBalanceAfter,
        Long requestedOn,
        Long processedOn,
        // Payout Summary
        BigDecimal amountRequested,
        BigDecimal processingFee,
        BigDecimal amountDisbursed,
        String currency,
        String payoutMethod,
        // Bank Details
        String bankName,
        String accountName,
        String accountNumber,
        // Transaction Processing
        String gatewayProvider,
        String gatewayReference,
        String internalTransactionId,
        String disbursementType,
        String processedBy,
        // Note
        String note) {
}
