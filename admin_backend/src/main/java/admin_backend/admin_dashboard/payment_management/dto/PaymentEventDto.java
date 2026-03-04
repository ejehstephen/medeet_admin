package admin_backend.admin_dashboard.payment_management.dto;

import java.math.BigDecimal;

public record PaymentEventDto(
        String eventTitle,
        String description,
        BigDecimal amount,
        Long createdAt,
        String status) {
}
