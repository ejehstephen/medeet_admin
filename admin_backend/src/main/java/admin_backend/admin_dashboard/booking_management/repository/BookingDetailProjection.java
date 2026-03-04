package admin_backend.admin_dashboard.booking_management.repository;

public interface BookingDetailProjection {
    String getAppointmentId();

    String getStatus();

    Long getScheduledAt();

    Long getCreatedAt();

    Integer getNoOfTimesRescheduled();

    // Patient
    String getPatientId();

    String getPatientName();

    String getPatientEmail();

    String getPatientPhone();

    String getPatientStatus();

    // Consultation
    String getBookingType();

    Integer getSessionDuration();

    // Doctor
    String getDoctorId();

    String getDoctorName();

    String getDoctorSpeciality();
}
