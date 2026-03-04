package admin_backend.admin_dashboard.payment_management.repository;

import java.math.BigDecimal;

public interface TimelineEventProjection {
    String getTxId();

    String getTxType();

    BigDecimal getAmount();

    Long getCreatedAt();

    String getStatus();
}
