package admin_backend.admin_dashboard.consultation_management.dto;

public record ConsultationDetailDto(
                String sessionId,
                String status,
                String consultType,
                Double duration,
                Long startTime,
                Long endTime,
                String patientId,
                String patientName,
                String patientEmail,
                String patientPhone,
                String doctorId,
                String doctorName,
                String doctorSpeciality,
                Boolean flagged) {
}
