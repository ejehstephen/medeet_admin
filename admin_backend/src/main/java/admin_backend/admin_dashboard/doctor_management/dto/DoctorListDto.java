package admin_backend.admin_dashboard.doctor_management.dto;

import java.math.BigInteger;

public record DoctorListDto(
        String doctorId,
        String doctorName,
        String phoneNumber,
        BigInteger dateJoined,
        String speciality,
        Double ratings,
        String status) {

    public DoctorListDto(
            String doctorId,
            String firstName,
            String lastName,
            String phoneCode,
            String phoneNo,
            BigInteger dateJoined,
            String speciality,
            Double ratings,
            String status) {
        this(
                doctorId,
                (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : ""),
                (phoneCode != null ? phoneCode : "") + (phoneNo != null ? phoneNo : ""),
                dateJoined,
                speciality,
                ratings != null ? ratings : 0.0,
                status);
    }
}
