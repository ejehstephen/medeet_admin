package admin_backend.admin_dashboard.overview.bookings_table.dto;

public record BookingRowDto(
        String appointmentId,
        String patientName,
        String doctorName,
        String bookingType,
        Long scheduledAt,
        String bookingStatus,
        Long createdAt) {
}
