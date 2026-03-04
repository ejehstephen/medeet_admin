package admin_backend.admin_dashboard.patient_management.dto;

import java.math.BigInteger;

public record PatientDetailDto(
        String patientId,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String gender,
        Long dob,
        String address,
        BigInteger dateJoined,
        String status,
        Boolean flagged,
        Long totalBookings,
        Long totalConsults) {
}
