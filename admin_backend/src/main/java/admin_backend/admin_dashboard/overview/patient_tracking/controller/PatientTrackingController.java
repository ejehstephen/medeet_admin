package admin_backend.admin_dashboard.overview.patient_tracking.controller;

import admin_backend.admin_dashboard.overview.patient_tracking.dto.PatientTrackingDto;
import admin_backend.admin_dashboard.overview.patient_tracking.service.PatientTrackingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
public class PatientTrackingController {

    private final PatientTrackingService patientTrackingService;

    public PatientTrackingController(PatientTrackingService patientTrackingService) {
        this.patientTrackingService = patientTrackingService;
    }

    @GetMapping("/patient-tracking")
    public ResponseEntity<PatientTrackingDto> getPatientTracking(
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(patientTrackingService.getPatientTracking(days));
    }
}
