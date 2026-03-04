package admin_backend.admin_dashboard.shared.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "provider_appointments")
public class AdminAppointmentEntity {

    @Id
    @Column(name = "appointment_id")
    private String appointmentId;

    @Column(name = "appointment_patient_uid")
    private String appointmentPatientUid;

    @Column(name = "appointment_status")
    private String appointmentStatus;

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getAppointmentPatientUid() {
        return appointmentPatientUid;
    }

    public void setAppointmentPatientUid(String appointmentPatientUid) {
        this.appointmentPatientUid = appointmentPatientUid;
    }

    public String getAppointmentStatus() {
        return appointmentStatus;
    }

    public void setAppointmentStatus(String appointmentStatus) {
        this.appointmentStatus = appointmentStatus;
    }
}
