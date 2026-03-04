package admin_backend.admin_dashboard.payment_management.dto;

import java.math.BigDecimal;

public record PayoutListDto(
        String txId,
        String doctorName,
        String bankDetails,
        BigDecimal amtRequested,
        BigDecimal amtDisbursed,
        Long requestDate,
        String status) {
}
