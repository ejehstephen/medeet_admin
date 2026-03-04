package admin_backend.admin_dashboard.payment_management.repository;

import java.math.BigDecimal;

public interface PatientPaymentListProjection {
    String getTxId();

    String getPatientName();

    String getConsultType();

    BigDecimal getAmountPaid();

    BigDecimal getPlatformFee();

    Long getPaidAt();

    String getStatus();
}
