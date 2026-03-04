package admin_backend.admin_dashboard.consultation_management.controller;

import admin_backend.admin_dashboard.consultation_management.dto.ConsultationDetailDto;
import admin_backend.admin_dashboard.consultation_management.dto.ConsultationListDto;
import admin_backend.admin_dashboard.consultation_management.dto.ConsultationMetricsDto;
import admin_backend.admin_dashboard.consultation_management.service.ConsultationManagementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/consultation-management")
public class ConsultationManagementController {

    private final ConsultationManagementService service;

    public ConsultationManagementController(ConsultationManagementService service) {
        this.service = service;
    }

    @GetMapping("/metrics")
    public ResponseEntity<ConsultationMetricsDto> getMetrics() {
        return ResponseEntity.ok(service.getMetrics());
    }

    @GetMapping("/list")
    public ResponseEntity<Page<ConsultationListDto>> getConsultationList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String consultType,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long startedFrom,
            @RequestParam(required = false) Long startedTo) {

        int safeSize = Math.min(size, 100);
        Pageable pageable = PageRequest.of(page, safeSize, Sort.unsorted());

        return ResponseEntity.ok(
                service.getConsultationList(pageable, status, consultType, search, startedFrom, startedTo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConsultationDetailDto> getConsultationDetail(@PathVariable("id") String id) {
        return service.getConsultationDetail(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/flag")
    public ResponseEntity<String> flagConsultation(@PathVariable("id") String id) {
        boolean updated = service.flagConsultation(id);
        if (updated) {
            return ResponseEntity.ok("Consultation flag toggled successfully.");
        }
        return ResponseEntity.notFound().build();
    }
}
