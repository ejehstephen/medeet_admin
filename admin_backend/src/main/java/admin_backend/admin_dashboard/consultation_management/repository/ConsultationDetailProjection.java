package admin_backend.admin_dashboard.consultation_management.repository;

public interface ConsultationDetailProjection {
    String getSessionId();

    String getStatus();

    String getConsultType();

    Double getDuration();

    Long getStartTime();

    Long getEndTime();

    String getPatientId();

    String getPatientName();

    String getPatientEmail();

    String getPatientPhone();

    String getDoctorId();

    String getDoctorName();

    String getDoctorSpeciality();

    Boolean getFlagged();
}
