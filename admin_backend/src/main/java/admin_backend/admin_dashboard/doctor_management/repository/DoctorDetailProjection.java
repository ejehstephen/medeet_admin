package admin_backend.admin_dashboard.doctor_management.repository;

import java.math.BigInteger;

public interface DoctorDetailProjection {
    String getDoctorId();

    String getFirstName();

    String getLastName();

    String getEmail();

    String getPhoneNumber();

    String getGender();

    String getSpeciality();

    String getLicenseNo();

    String getBio();

    BigInteger getDateJoined();

    String getStatus();

    Boolean getFlagged();

    Long getTotalConsults();
}
