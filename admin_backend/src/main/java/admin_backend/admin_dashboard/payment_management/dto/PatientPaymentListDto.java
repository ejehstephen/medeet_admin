package admin_backend.admin_dashboard.payment_management.dto;

import java.math.BigDecimal;

public record PatientPaymentListDto(
        String txId,
        String patientName,
        String consultType,
        BigDecimal amountPaid,
        BigDecimal platformFee,
        Long paidAt,
        String status) {
}
