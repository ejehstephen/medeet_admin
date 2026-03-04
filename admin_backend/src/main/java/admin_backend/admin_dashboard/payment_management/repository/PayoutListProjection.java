package admin_backend.admin_dashboard.payment_management.repository;

import java.math.BigDecimal;

public interface PayoutListProjection {
    String getTxId();

    String getDoctorName();

    String getBankDetails();

    BigDecimal getAmtRequested();

    BigDecimal getAmtDisbursed();

    Long getRequestDate();

    String getStatus();
}
