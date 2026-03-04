package admin_backend.admin_dashboard.payment_management.dto;

import java.math.BigDecimal;

public record PaymentMetricsDto(
        BigDecimal totalRevenue,
        BigDecimal doctorPayouts,
        BigDecimal platformEarnings) {
}
