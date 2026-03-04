package admin_backend.admin_dashboard.overview.metrics.dto;

public record OverviewMetricsDto(
                PatientMetricDto patientMetrics,
                DoctorMetricDto doctorMetrics,
                BookingMetricDto bookingMetrics,
                ConsultationMetricDto consultationMetrics) {
        public record PatientMetricDto(long totalPatients, long newPatientsInPeriod, double growthPercentage) {
        }

        public record DoctorMetricDto(long totalDoctors, long newDoctorsInPeriod, double growthPercentage) {
        }

        public record BookingMetricDto(long totalBookings, long newBookingsInPeriod, double growthPercentage) {
        }

        public record ConsultationMetricDto(long activeConsultations, long newConsultationsInPeriod,
                        double growthPercentage) {
        }
}
