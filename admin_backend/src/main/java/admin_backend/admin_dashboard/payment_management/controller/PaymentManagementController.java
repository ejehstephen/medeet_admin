package admin_backend.admin_dashboard.payment_management.controller;

import admin_backend.admin_dashboard.payment_management.dto.*;
import admin_backend.admin_dashboard.payment_management.service.PaymentManagementService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/payment-management")
public class PaymentManagementController {

    private final PaymentManagementService service;

    public PaymentManagementController(PaymentManagementService service) {
        this.service = service;
    }

    // ── Metrics ───────────────────────────────────────────────────────────────

    @GetMapping("/metrics")
    public ResponseEntity<PaymentMetricsDto> getMetrics() {
        return ResponseEntity.ok(service.getMetrics());
    }

    // ── Patient Payments ──────────────────────────────────────────────────────

    @GetMapping("/patient-payments")
    public ResponseEntity<Page<PatientPaymentListDto>> getPatientPayments(
            @RequestParam(required = false) String bookingType,
            @RequestParam(required = false) Long fromMs,
            @RequestParam(required = false) Long toMs,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.getPatientPayments(bookingType, fromMs, toMs, search, page, size));
    }

    @GetMapping("/patient-payments/{txId}")
    public ResponseEntity<PatientPaymentDetailDto> getPatientPaymentById(@PathVariable String txId) {
        return ResponseEntity.ok(service.getPatientPaymentById(txId));
    }

    @PatchMapping("/patient-payments/{txId}/refund")
    public ResponseEntity<?> initiateRefund(@PathVariable String txId) {
        service.initiateRefund(txId);
        return ResponseEntity.ok(Map.of("message", "Refund initiated successfully"));
    }

    @PatchMapping("/patient-payments/{txId}/note")
    public ResponseEntity<?> updatePatientPaymentNote(@PathVariable String txId,
            @RequestBody Map<String, String> body) {
        String note = body.get("note");
        service.updateNote(txId, note);
        return ResponseEntity.ok(Map.of("message", "Note added successfully"));
    }

    // ── Payouts ───────────────────────────────────────────────────────────────

    @GetMapping("/payouts")
    public ResponseEntity<Page<PayoutListDto>> getPayouts(
            @RequestParam(required = false) Long fromMs,
            @RequestParam(required = false) Long toMs,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.getPayouts(fromMs, toMs, search, page, size));
    }

    @GetMapping("/payouts/{txId}")
    public ResponseEntity<PayoutDetailDto> getPayoutById(@PathVariable String txId) {
        return ResponseEntity.ok(service.getPayoutById(txId));
    }

    @PatchMapping("/payouts/{txId}/note")
    public ResponseEntity<?> updatePayoutNote(@PathVariable String txId, @RequestBody Map<String, String> body) {
        String note = body.get("note");
        service.updateNote(txId, note);
        return ResponseEntity.ok(Map.of("message", "Note added successfully"));
    }
}
