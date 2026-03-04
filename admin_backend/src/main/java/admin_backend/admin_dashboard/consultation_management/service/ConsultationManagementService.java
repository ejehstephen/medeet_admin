package admin_backend.admin_dashboard.consultation_management.service;

import admin_backend.admin_dashboard.consultation_management.dto.ConsultationDetailDto;
import admin_backend.admin_dashboard.consultation_management.dto.ConsultationListDto;
import admin_backend.admin_dashboard.consultation_management.dto.ConsultationMetricsDto;
import admin_backend.admin_dashboard.consultation_management.repository.ConsultationDetailProjection;
import admin_backend.admin_dashboard.consultation_management.repository.ConsultationListProjection;
import admin_backend.admin_dashboard.consultation_management.repository.ConsultationManagementRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ConsultationManagementService {

    private final ConsultationManagementRepository repository;

    public ConsultationManagementService(ConsultationManagementRepository repository) {
        this.repository = repository;
    }

    public ConsultationMetricsDto getMetrics() {
        return new ConsultationMetricsDto(
                repository.countTotal(),
                repository.countCompleted(),
                repository.countOngoing(),
                repository.countNoShow());
    }

    // Map UI status label → raw DB status for filtering
    private String toRawStatus(String uiStatus) {
        if (uiStatus == null)
            return null;
        return switch (uiStatus.toLowerCase()) {
            case "completed" -> "Passed";
            case "no-show" -> "Cancelled";
            case "ongoing" -> "Accepted";
            default -> uiStatus;
        };
    }

    public Page<ConsultationListDto> getConsultationList(
            Pageable pageable, String status, String consultType,
            String search, Long startedFrom, Long startedTo) {
        String rawStatus = toRawStatus(status);
        return repository.findConsultations(rawStatus, consultType, search, startedFrom, startedTo, pageable)
                .map(this::toListDto);
    }

    public Optional<ConsultationDetailDto> getConsultationDetail(String id) {
        return repository.findConsultationById(id).map(this::toDetailDto);
    }

    public boolean flagConsultation(String id) {
        return repository.toggleFlag(id) > 0;
    }

    // ── Mapping helpers ──────────────────────────────────────────────────────

    private ConsultationListDto toListDto(ConsultationListProjection p) {
        return new ConsultationListDto(
                p.getSessionId(),
                p.getPatientName(),
                p.getDoctorName(),
                p.getConsultType(),
                p.getStartTime(),
                p.getEndTime(),
                p.getDuration(),
                p.getStatus(),
                Boolean.TRUE.equals(p.getFlagged()));
    }

    private ConsultationDetailDto toDetailDto(ConsultationDetailProjection p) {
        return new ConsultationDetailDto(
                p.getSessionId(),
                p.getStatus(),
                p.getConsultType(),
                p.getDuration(),
                p.getStartTime(),
                p.getEndTime(),
                p.getPatientId(),
                p.getPatientName(),
                p.getPatientEmail(),
                p.getPatientPhone(),
                p.getDoctorId(),
                p.getDoctorName(),
                p.getDoctorSpeciality(),
                Boolean.TRUE.equals(p.getFlagged()));
    }
}
