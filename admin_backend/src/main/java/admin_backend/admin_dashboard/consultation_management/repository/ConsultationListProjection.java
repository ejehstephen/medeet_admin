package admin_backend.admin_dashboard.consultation_management.repository;

public interface ConsultationListProjection {
    String getSessionId();

    String getPatientName();

    String getDoctorName();

    String getConsultType();

    Long getStartTime();

    Long getEndTime();

    Double getDuration();

    String getStatus();

    Boolean getFlagged();
}
