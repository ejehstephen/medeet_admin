package admin_backend.admin_dashboard.booking_management.dto;

public record BookingDetailDto(
                // Appointment info
                String appointmentId,
                String status,
                Long scheduledAt,
                Long createdAt,
                Integer noOfTimesRescheduled,
                // Patient info
                String patientId,
                String patientName,
                String patientEmail,
                String patientPhone,
                String patientStatus,
                // Consultation info
                String bookingType,
                Integer sessionDuration,
                // Doctor info
                String doctorId,
                String doctorName,
                String doctorSpeciality) {
}
