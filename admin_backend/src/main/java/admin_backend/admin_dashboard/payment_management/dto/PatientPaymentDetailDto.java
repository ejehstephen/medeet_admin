package admin_backend.admin_dashboard.payment_management.dto;

import java.math.BigDecimal;
import java.util.List;

public record PatientPaymentDetailDto(
        String txId,
        String status,
        // Patient & Booking Info
        String patientName,
        String patientContact,
        String bookingId,
        String doctorName,
        String consultType,
        // Payment Details
        BigDecimal amountPaid,
        BigDecimal platformFee,
        BigDecimal doctorShare,
        String paymentMethod,
        String paymentGatewayRef,
        Long paidAt,
        // Events
        List<PaymentEventDto> timeline,
        // Note
        String note) {
}
