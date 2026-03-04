package admin_backend.admin_dashboard.doctor_management.controller;

import admin_backend.admin_dashboard.doctor_management.dto.DoctorDetailDto;
import admin_backend.admin_dashboard.doctor_management.dto.DoctorListDto;
import admin_backend.admin_dashboard.doctor_management.dto.DoctorMetricsDto;
import admin_backend.admin_dashboard.doctor_management.service.DoctorManagementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/doctor-management")
public class DoctorManagementController {

    private final DoctorManagementService doctorManagementService;

    public DoctorManagementController(DoctorManagementService doctorManagementService) {
        this.doctorManagementService = doctorManagementService;
    }

    @GetMapping("/metrics")
    public ResponseEntity<DoctorMetricsDto> getMetrics() {
        return ResponseEntity.ok(doctorManagementService.getDoctorMetrics());
    }

    @GetMapping("/list")
    public ResponseEntity<Page<DoctorListDto>> getList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long dateJoinedFrom,
            @RequestParam(required = false) Long dateJoinedTo) {

        // Cap page size to prevent abuse (e.g. ?size=1000000 crashing the DB)
        int safeSize = Math.min(size, 100);
        Pageable pageable = PageRequest.of(page, safeSize, Sort.by(Sort.Direction.DESC, "userCreatedAt"));

        java.math.BigInteger from = dateJoinedFrom != null ? java.math.BigInteger.valueOf(dateJoinedFrom) : null;
        java.math.BigInteger to = dateJoinedTo != null ? java.math.BigInteger.valueOf(dateJoinedTo) : null;

        return ResponseEntity
                .ok(doctorManagementService.getDoctorList(pageable, search, status, from, to));
    }

    @PatchMapping("/{id}/suspend")
    public ResponseEntity<String> suspendDoctor(@PathVariable("id") String doctorId) {
        boolean updated = doctorManagementService.suspendDoctor(doctorId);
        if (updated) {
            return ResponseEntity.ok("Doctor account suspended successfully.");
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<String> activateDoctor(@PathVariable("id") String doctorId) {
        boolean updated = doctorManagementService.activateDoctor(doctorId);
        if (updated) {
            return ResponseEntity.ok("Doctor account activated successfully.");
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorDetailDto> getDoctorDetail(@PathVariable("id") String id) {
        return doctorManagementService.getDoctorDetail(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/flag")
    public ResponseEntity<String> flagDoctor(@PathVariable("id") String id) {
        boolean updated = doctorManagementService.flagDoctor(id);
        if (updated)
            return ResponseEntity.ok("Doctor flag toggled successfully.");
        return ResponseEntity.notFound().build();
    }
}
