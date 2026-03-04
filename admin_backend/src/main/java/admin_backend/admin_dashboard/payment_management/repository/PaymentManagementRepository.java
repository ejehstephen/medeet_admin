package admin_backend.admin_dashboard.payment_management.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

// Using users table entity solely as a base to anchor the native queries
import admin_backend.admin_dashboard.shared.domain.AdminUserEntity;

public interface PaymentManagementRepository extends JpaRepository<AdminUserEntity, String> {

        // ── Metrics ───────────────────────────────────────────────────────────────

        @Query(value = "SELECT SUM(tx_amount) FROM transactions WHERE tx_type = 'credit' AND tx_status = 'Successful'", nativeQuery = true)
        BigDecimal sumTotalRevenue();

        @Query(value = "SELECT SUM(tx_amount) FROM transactions WHERE tx_type = 'payout' AND tx_status = 'Successful'", nativeQuery = true)
        BigDecimal sumDoctorPayouts();

        @Query(value = "SELECT SUM(f.amount) FROM fees f " +
                        "JOIN transactions t ON f.transaction_id = t.tx_id " +
                        "WHERE f.role = 'PLATFORM' AND t.tx_status = 'Successful'", nativeQuery = true)
        BigDecimal sumPlatformEarnings();

        // ── Patient Payments List ─────────────────────────────────────────────────

        @Query(value = "SELECT " +
                        "  t.tx_id AS txId, " +
                        "  t.tx_status AS status, " +
                        "  IFNULL(CONCAT(p.first_name, ' ', p.last_name), t.tx_name) AS patientName, " +
                        "  IFNULL(s.session_type, 'Consultation') AS consultType, " +
                        "  t.tx_amount AS amountPaid, " +
                        "  IFNULL(f.amount, 0) AS platformFee, " +
                        "  t.tx_created_at AS paidAt " +
                        "FROM transactions t " +
                        "LEFT JOIN users u ON t.tx_uid = u.uid " +
                        "LEFT JOIN profiles p ON u.uid = p.users_uid " +
                        "LEFT JOIN sessions s ON t.tx_reference = s.session_id " +
                        "LEFT JOIN fees f ON t.tx_id = f.transaction_id AND f.role = 'PLATFORM' " +
                        "WHERE t.tx_type = 'credit' " +
                        "  AND (:bookingType IS NULL OR s.session_type = :bookingType) " +
                        "  AND (:fromMs IS NULL OR t.tx_created_at >= :fromMs) " +
                        "  AND (:toMs   IS NULL OR t.tx_created_at <= :toMs) " +
                        "  AND (:search IS NULL OR t.tx_id LIKE CONCAT('%', :search, '%') OR p.first_name LIKE CONCAT('%', :search, '%') OR p.last_name LIKE CONCAT('%', :search, '%'))", countQuery = "SELECT COUNT(*) FROM transactions t "
                                        +
                                        "LEFT JOIN users u ON t.tx_uid = u.uid " +
                                        "LEFT JOIN profiles p ON u.uid = p.users_uid " +
                                        "LEFT JOIN sessions s ON t.tx_reference = s.session_id " +
                                        "WHERE t.tx_type = 'credit' " +
                                        "  AND (:bookingType IS NULL OR s.session_type = :bookingType) " +
                                        "  AND (:fromMs IS NULL OR t.tx_created_at >= :fromMs) " +
                                        "  AND (:toMs   IS NULL OR t.tx_created_at <= :toMs) " +
                                        "  AND (:search IS NULL OR t.tx_id LIKE CONCAT('%', :search, '%') OR p.first_name LIKE CONCAT('%', :search, '%') OR p.last_name LIKE CONCAT('%', :search, '%'))", nativeQuery = true)
        Page<PatientPaymentListProjection> findPatientPayments(
                        @Param("bookingType") String bookingType,
                        @Param("fromMs") Long fromMs,
                        @Param("toMs") Long toMs,
                        @Param("search") String search,
                        Pageable pageable);

        // ── Patient Payment Detail ────────────────────────────────────────────────

        @Query(value = "SELECT " +
                        "  t.tx_id AS txId, " +
                        "  t.tx_status AS status, " +
                        "  IFNULL(CONCAT(p.first_name, ' ', p.last_name), t.tx_name) AS patientName, " +
                        "  t.tx_email AS patientEmail, " +
                        "  p.phone_no AS patientPhone, " +
                        "  pa.appointment_id AS bookingId, " +
                        "  IFNULL(CONCAT(dp.first_name, ' ', dp.last_name), 'Unknown Doctor') AS doctorName, " +
                        "  IFNULL(s.session_type, 'Consultation') AS consultType, " +
                        "  t.tx_amount AS amountPaid, " +
                        "  IFNULL(f.amount, 0) AS platformFee, " +
                        "  t.tx_payment_method AS paymentMethod, " +
                        "  t.tx_reference AS paymentGatewayRef, " +
                        "  t.tx_created_at AS paidAt, " +
                        "  t.tx_note AS note " +
                        "FROM transactions t " +
                        "LEFT JOIN users u ON t.tx_uid = u.uid " +
                        "LEFT JOIN profiles p ON u.uid = p.users_uid " +
                        "LEFT JOIN sessions s ON t.tx_reference = s.session_id " +
                        "LEFT JOIN provider_appointments pa ON pa.appointment_session_id = s.session_id " +
                        "LEFT JOIN users du ON IFNULL(s.session_provider_uid, pa.appointment_provider_uid) = du.uid " +
                        "LEFT JOIN profiles dp ON du.uid = dp.users_uid " +
                        "LEFT JOIN fees f ON t.tx_id = f.transaction_id AND f.role = 'PLATFORM' " +
                        "WHERE t.tx_id = :txId", nativeQuery = true)
        Optional<PatientPaymentDetailProjection> findPatientPaymentById(@Param("txId") String txId);

        @Query(value = "SELECT " +
                        "  tx_id AS txId, " +
                        "  tx_type AS txType, " +
                        "  tx_amount AS amount, " +
                        "  tx_created_at AS createdAt, " +
                        "  tx_status AS status " +
                        "FROM transactions " +
                        "WHERE tx_reference = :reference " +
                        "ORDER BY tx_created_at ASC", nativeQuery = true)
        List<TimelineEventProjection> findTimelineEventsByReference(@Param("reference") String reference);

        // ── Payouts List ──────────────────────────────────────────────────────────

        @Query(value = "SELECT " +
                        "  t.tx_id AS txId, " +
                        "  IFNULL(CONCAT(p.first_name, ' ', p.last_name), t.tx_name) AS doctorName, " +
                        "  CONCAT(t.tx_bank, ' - ', t.tx_account_number) AS bankDetails, " +
                        "  t.tx_amount AS amtRequested, " +
                        "  IF(t.tx_status = 'Successful', t.tx_amount, 0) AS amtDisbursed, " +
                        "  t.tx_created_at AS requestDate, " +
                        "  t.tx_status AS status " +
                        "FROM transactions t " +
                        "LEFT JOIN users u ON t.tx_uid = u.uid " +
                        "LEFT JOIN profiles p ON u.uid = p.users_uid " +
                        "WHERE t.tx_type = 'payout' " +
                        "  AND (:fromMs IS NULL OR t.tx_created_at >= :fromMs) " +
                        "  AND (:toMs   IS NULL OR t.tx_created_at <= :toMs) " +
                        "  AND (:search IS NULL OR t.tx_id LIKE CONCAT('%', :search, '%') OR p.first_name LIKE CONCAT('%', :search, '%') OR p.last_name LIKE CONCAT('%', :search, '%'))", countQuery = "SELECT COUNT(*) FROM transactions t "
                                        +
                                        "LEFT JOIN users u ON t.tx_uid = u.uid " +
                                        "LEFT JOIN profiles p ON u.uid = p.users_uid " +
                                        "WHERE t.tx_type = 'payout' " +
                                        "  AND (:fromMs IS NULL OR t.tx_created_at >= :fromMs) " +
                                        "  AND (:toMs   IS NULL OR t.tx_created_at <= :toMs) " +
                                        "  AND (:search IS NULL OR t.tx_id LIKE CONCAT('%', :search, '%') OR p.first_name LIKE CONCAT('%', :search, '%') OR p.last_name LIKE CONCAT('%', :search, '%'))", nativeQuery = true)
        Page<PayoutListProjection> findPayouts(
                        @Param("fromMs") Long fromMs,
                        @Param("toMs") Long toMs,
                        @Param("search") String search,
                        Pageable pageable);

        // ── Payout Detail ─────────────────────────────────────────────────────────

        @Query(value = "SELECT " +
                        "  t.tx_id AS txId, " +
                        "  t.tx_status AS status, " +
                        "  IFNULL(CONCAT(p.first_name, ' ', p.last_name), t.tx_name) AS doctorName, " +
                        "  t.tx_email AS doctorEmail, " +
                        "  p.phone_no AS doctorPhone, " +
                        "  p.speciality AS specialty, " +
                        "  t.tx_wallet_balance_before AS walletBalanceBefore, " +
                        "  t.tx_wallet_balance_after AS walletBalanceAfter, " +
                        "  t.tx_created_at AS requestedOn, " +
                        "  t.tx_processed_at AS processedOn, " +
                        "  t.tx_amount AS amountRequested, " +
                        "  t.tx_processing_fee AS processingFee, " +
                        "  IF(t.tx_status = 'Successful', t.tx_amount - t.tx_processing_fee, 0) AS amountDisbursed, " +
                        "  t.tx_currency AS currency, " +
                        "  t.tx_payment_method AS payoutMethod, " +
                        "  t.tx_bank AS bankName, " +
                        "  t.tx_name AS accountName, " +
                        "  t.tx_account_number AS accountNumber, " +
                        "  t.tx_gateway_provider AS gatewayProvider, " +
                        "  t.tx_reference AS gatewayReference, " +
                        "  t.tx_internal_id AS internalTransactionId, " +
                        "  t.tx_disbursement_type AS disbursementType, " +
                        "  t.tx_processed_by AS processedBy, " +
                        "  t.tx_note AS note " +
                        "FROM transactions t " +
                        "LEFT JOIN users u ON t.tx_uid = u.uid " +
                        "LEFT JOIN profiles p ON u.uid = p.users_uid " +
                        "WHERE t.tx_id = :txId", nativeQuery = true)
        Optional<PayoutDetailProjection> findPayoutById(@Param("txId") String txId);

        // ── Actions ───────────────────────────────────────────────────────────────

        @Modifying
        @Query(value = "UPDATE transactions SET tx_status = 'Refunded' WHERE tx_id = :txId", nativeQuery = true)
        void initiateRefund(@Param("txId") String txId);

        @Modifying
        @Query(value = "UPDATE transactions SET tx_note = :note WHERE tx_id = :txId", nativeQuery = true)
        void updateNote(@Param("txId") String txId, @Param("note") String note);
}
