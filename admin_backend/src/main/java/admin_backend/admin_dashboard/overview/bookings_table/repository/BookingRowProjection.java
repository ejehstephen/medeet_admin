package admin_backend.admin_dashboard.overview.bookings_table.repository;

public interface BookingRowProjection {
    String getAppointmentId();

    String getPatientName();

    String getDoctorName();

    String getBookingType();

    Long getScheduledAt();

    String getBookingStatus();

    Long getCreatedAt();
}
