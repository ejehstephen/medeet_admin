package admin_backend.admin_dashboard.booking_management.dto;

public record BookingListDto(
        String appointmentId,
        String patientName,
        String doctorName,
        String bookingType,
        Long scheduledAt,
        String status,
        Long createdAt) {
}
