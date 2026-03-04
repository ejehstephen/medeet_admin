package admin_backend.admin_dashboard.payment_management.repository;

import java.math.BigDecimal;

public interface PayoutDetailProjection {
    String getTxId();

    String getStatus();

    String getDoctorName();

    String getDoctorEmail();

    String getDoctorPhone();

    String getSpecialty();

    BigDecimal getWalletBalanceBefore();

    BigDecimal getWalletBalanceAfter();

    Long getRequestedOn();

    Long getProcessedOn();

    BigDecimal getAmountRequested();

    BigDecimal getProcessingFee();

    BigDecimal getAmountDisbursed();

    String getCurrency();

    String getPayoutMethod();

    String getBankName();

    String getAccountName();

    String getAccountNumber();

    String getGatewayProvider();

    String getGatewayReference();

    String getInternalTransactionId();

    String getDisbursementType();

    String getProcessedBy();

    String getNote();
}
