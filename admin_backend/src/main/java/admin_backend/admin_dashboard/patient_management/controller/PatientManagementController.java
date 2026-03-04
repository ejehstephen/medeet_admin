package admin_backend.admin_dashboard.patient_management.controller;

import admin_backend.admin_dashboard.patient_management.dto.PatientDetailDto;
import admin_backend.admin_dashboard.patient_management.dto.PatientListDto;
import admin_backend.admin_dashboard.patient_management.dto.PatientMetricsDto;
import admin_backend.admin_dashboard.patient_management.service.PatientManagementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/patient-management")
public class PatientManagementController {

    private final PatientManagementService patientManagementService;

    public PatientManagementController(PatientManagementService patientManagementService) {
        this.patientManagementService = patientManagementService;
    }

    @GetMapping("/metrics")
    public ResponseEntity<PatientMetricsDto> getMetrics() {
        return ResponseEntity.ok(patientManagementService.getPatientMetrics());
    }

    @GetMapping("/list")
    public ResponseEntity<Page<PatientListDto>> getList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long dateJoinedFrom,
            @RequestParam(required = false) Long dateJoinedTo,
            @RequestParam(required = false) Boolean hasActiveBooking) {

        // Cap page size to prevent abuse (e.g. ?size=1000000 crashing the DB)
        int safeSize = Math.min(size, 100);
        Pageable pageable = PageRequest.of(page, safeSize, Sort.by(Sort.Direction.DESC, "userCreatedAt"));

        java.math.BigInteger from = dateJoinedFrom != null ? java.math.BigInteger.valueOf(dateJoinedFrom) : null;
        java.math.BigInteger to = dateJoinedTo != null ? java.math.BigInteger.valueOf(dateJoinedTo) : null;

        return ResponseEntity
                .ok(patientManagementService.getPatientList(pageable, search, status, from, to, hasActiveBooking));
    }

    @PatchMapping("/{id}/suspend")
    public ResponseEntity<String> suspendPatient(@PathVariable("id") String patientId) {
        boolean updated = patientManagementService.suspendPatient(patientId);
        if (updated) {
            return ResponseEntity.ok("Patient account suspended successfully.");
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<String> activatePatient(@PathVariable("id") String patientId) {
        boolean updated = patientManagementService.activatePatient(patientId);
        if (updated) {
            return ResponseEntity.ok("Patient account activated successfully.");
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientDetailDto> getPatientDetail(@PathVariable("id") String id) {
        return patientManagementService.getPatientDetail(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/flag")
    public ResponseEntity<String> flagPatient(@PathVariable("id") String id) {
        boolean updated = patientManagementService.flagPatient(id);
        if (updated)
            return ResponseEntity.ok("Patient flag toggled successfully.");
        return ResponseEntity.notFound().build();
    }
}
