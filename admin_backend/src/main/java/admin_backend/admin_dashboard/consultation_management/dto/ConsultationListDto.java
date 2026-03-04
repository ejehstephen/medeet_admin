package admin_backend.admin_dashboard.consultation_management.dto;

public record ConsultationListDto(
                String sessionId,
                String patientName,
                String doctorName,
                String consultType,
                Long startTime,
                Long endTime,
                Double duration,
                String status,
                Boolean flagged) {
}
