package admin_backend.admin_dashboard.doctor_management.dto;

public record DoctorMetricsDto(
        long totalDoctors,
        long activeDoctors,
        long suspendedAccounts,
        long doctorsWithActiveBookings) {
}
