package admin_backend.admin_dashboard.consultation_management.dto;

public record ConsultationMetricsDto(
        long total,
        long completed,
        long ongoing,
        long noShow) {
}
