package admin_backend.admin_dashboard.payment_management.repository;

import java.math.BigDecimal;

public interface PatientPaymentDetailProjection {
    String getTxId();

    String getStatus();

    String getPatientName();

    String getPatientEmail();

    String getPatientPhone();

    String getBookingId();

    String getDoctorName();

    String getConsultType();

    BigDecimal getAmountPaid();

    BigDecimal getPlatformFee();

    String getPaymentMethod();

    String getPaymentGatewayRef();

    Long getPaidAt();

    String getNote();
}
