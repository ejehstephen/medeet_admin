package admin_backend.admin_dashboard.patient_management.dto;

import java.math.BigInteger;

public record PatientListDto(
        String patientId,
        String patientName,
        String email,
        String phoneNumber,
        BigInteger dateJoined,
        Long bookings,
        Long consults,
        String status) {
    public PatientListDto(String patientId, String firstName, String lastName, String email,
            String phoneCode, String phoneNo, BigInteger dateJoined,
            Long bookings, Long consults, String status) {
        this(
                patientId,
                (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : ""),
                email,
                (phoneCode != null ? phoneCode : "") + (phoneNo != null ? phoneNo : ""),
                dateJoined,
                bookings,
                consults,
                status);
    }
}
