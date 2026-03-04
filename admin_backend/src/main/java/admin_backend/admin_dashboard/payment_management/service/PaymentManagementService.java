package admin_backend.admin_dashboard.payment_management.service;

import admin_backend.admin_dashboard.payment_management.dto.*;
import admin_backend.admin_dashboard.payment_management.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaymentManagementService {

    private final PaymentManagementRepository repository;

    public PaymentManagementService(PaymentManagementRepository repository) {
        this.repository = repository;
    }

    public PaymentMetricsDto getMetrics() {
        BigDecimal totalRevenue = repository.sumTotalRevenue();
        BigDecimal doctorPayouts = repository.sumDoctorPayouts();
        BigDecimal platformEarnings = repository.sumPlatformEarnings();

        return new PaymentMetricsDto(
                totalRevenue != null ? totalRevenue : BigDecimal.ZERO,
                doctorPayouts != null ? doctorPayouts : BigDecimal.ZERO,
                platformEarnings != null ? platformEarnings : BigDecimal.ZERO);
    }

    public Page<PatientPaymentListDto> getPatientPayments(String bookingType, Long fromMs, Long toMs, String search,
            int page, int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100));
        return repository.findPatientPayments(bookingType, fromMs, toMs, search, pageable)
                .map(this::toListDto);
    }

    public PatientPaymentDetailDto getPatientPaymentById(String txId) {
        PatientPaymentDetailProjection proj = repository.findPatientPaymentById(txId)
                .orElseThrow(() -> new RuntimeException("Transaction not found."));

        List<PaymentEventDto> timeline = repository.findTimelineEventsByReference(proj.getPaymentGatewayRef())
                .stream()
                .map(e -> new PaymentEventDto(
                        e.getTxType().equalsIgnoreCase("credit") ? "Payment Event" : "Withdrawal Event",
                        "Transaction Event",
                        e.getAmount(),
                        e.getCreatedAt(),
                        e.getStatus()))
                .collect(Collectors.toList());

        BigDecimal doctorShare = proj.getAmountPaid().subtract(proj.getPlatformFee());

        return new PatientPaymentDetailDto(
                proj.getTxId(),
                proj.getStatus(),
                proj.getPatientName(),
                proj.getPatientEmail() + " | " + proj.getPatientPhone(),
                proj.getBookingId(),
                proj.getDoctorName(),
                proj.getConsultType(),
                proj.getAmountPaid(),
                proj.getPlatformFee(),
                doctorShare,
                proj.getPaymentMethod(),
                proj.getPaymentGatewayRef(),
                proj.getPaidAt(),
                timeline,
                proj.getNote());
    }

    public Page<PayoutListDto> getPayouts(Long fromMs, Long toMs, String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100));
        return repository.findPayouts(fromMs, toMs, search, pageable)
                .map(this::toPayoutListDto);
    }

    public PayoutDetailDto getPayoutById(String txId) {
        PayoutDetailProjection proj = repository.findPayoutById(txId)
                .orElseThrow(() -> new RuntimeException("Payout transaction not found."));

        return new PayoutDetailDto(
                proj.getTxId(),
                proj.getStatus(),
                proj.getDoctorName(),
                proj.getDoctorEmail() + " | " + proj.getDoctorPhone(),
                proj.getSpecialty(),
                proj.getWalletBalanceBefore(),
                proj.getWalletBalanceAfter(),
                proj.getRequestedOn(),
                proj.getProcessedOn(),
                proj.getAmountRequested(),
                proj.getProcessingFee(),
                proj.getAmountDisbursed(),
                proj.getCurrency(),
                proj.getPayoutMethod(),
                proj.getBankName(),
                proj.getAccountName(),
                proj.getAccountNumber(),
                proj.getGatewayProvider(),
                proj.getGatewayReference(),
                proj.getInternalTransactionId(),
                proj.getDisbursementType(),
                proj.getProcessedBy(),
                proj.getNote());
    }

    @Transactional
    public void initiateRefund(String txId) {
        repository.initiateRefund(txId);
    }

    @Transactional
    public void updateNote(String txId, String note) {
        repository.updateNote(txId, note);
    }

    // Mappers
    private PatientPaymentListDto toListDto(PatientPaymentListProjection p) {
        return new PatientPaymentListDto(
                p.getTxId(),
                p.getPatientName(),
                p.getConsultType(),
                p.getAmountPaid(),
                p.getPlatformFee(),
                p.getPaidAt(),
                p.getStatus());
    }

    private PayoutListDto toPayoutListDto(PayoutListProjection p) {
        return new PayoutListDto(
                p.getTxId(),
                p.getDoctorName(),
                p.getBankDetails(),
                p.getAmtRequested(),
                p.getAmtDisbursed(),
                p.getRequestDate(),
                p.getStatus());
    }
}
