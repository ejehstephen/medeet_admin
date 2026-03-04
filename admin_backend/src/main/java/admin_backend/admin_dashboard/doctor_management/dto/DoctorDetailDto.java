package admin_backend.admin_dashboard.doctor_management.dto;

import java.math.BigInteger;

public record DoctorDetailDto(
        String doctorId,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String gender,
        String speciality,
        String licenseNo,
        String bio,
        BigInteger dateJoined,
        String status,
        Boolean flagged,
        Long totalConsults) {
}
