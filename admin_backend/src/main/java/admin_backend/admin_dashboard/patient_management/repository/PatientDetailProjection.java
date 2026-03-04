package admin_backend.admin_dashboard.patient_management.repository;

import java.math.BigInteger;

public interface PatientDetailProjection {
    String getPatientId();

    String getFirstName();

    String getLastName();

    String getEmail();

    String getPhoneNumber();

    String getGender();

    Long getDob();

    String getAddress();

    BigInteger getDateJoined();

    String getStatus();

    Boolean getFlagged();

    Long getTotalBookings();

    Long getTotalConsults();
}
