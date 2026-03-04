package admin_backend.admin_dashboard.patient_management.dto;

public record PatientMetricsDto(
        long totalPatients,
        long activePatients,
        long suspendedAccounts,
        long patientsWithActiveBookings) {
}
