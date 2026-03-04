package admin_backend.admin_dashboard.booking_management.repository;

public interface BookingListProjection {
    String getAppointmentId();

    String getPatientName();

    String getDoctorName();

    String getBookingType();

    Long getScheduledAt();

    String getStatus();

    Long getCreatedAt();
}
