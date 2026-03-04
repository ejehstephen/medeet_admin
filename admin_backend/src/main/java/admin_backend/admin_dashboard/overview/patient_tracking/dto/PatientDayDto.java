package admin_backend.admin_dashboard.overview.patient_tracking.dto;

public record PatientDayDto(
                String day,
                String date,
                long male,
                long female) {
}
