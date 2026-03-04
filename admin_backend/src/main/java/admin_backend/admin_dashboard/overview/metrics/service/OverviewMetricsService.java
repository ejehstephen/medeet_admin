package admin_backend.admin_dashboard.overview.metrics.service;

import admin_backend.admin_dashboard.overview.metrics.dto.OverviewMetricsDto;
import admin_backend.admin_dashboard.overview.metrics.repository.OverviewMetricsRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class OverviewMetricsService {

    private final OverviewMetricsRepository repository;

    public OverviewMetricsService(OverviewMetricsRepository repository) {
        this.repository = repository;
    }

    public OverviewMetricsDto getUnifiedMetrics(int days) {
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("UTC"));
        ZonedDateTime startOfPeriod = now.minusDays(days).truncatedTo(ChronoUnit.DAYS);
        ZonedDateTime startOfPreviousPeriod = startOfPeriod.minusDays(days);

        long currentPeriodMs = startOfPeriod.toInstant().toEpochMilli();
        long previousPeriodMs = startOfPreviousPeriod.toInstant().toEpochMilli();
        long nowMs = Instant.now().toEpochMilli();

        // 1. Patient Metrics
        long totalPatients = repository.countTotalPatients();
        long currentPatients = repository.countPatientsCreatedAfter(currentPeriodMs);
        long previousPatients = repository.countPatientsBetween(previousPeriodMs, currentPeriodMs);
        double patientGrowth = calculateGrowthPercentage(currentPatients, previousPatients);
        OverviewMetricsDto.PatientMetricDto patientMetricDto = new OverviewMetricsDto.PatientMetricDto(
                totalPatients, currentPatients, patientGrowth);

        // 2. Doctor Metrics
        long totalDoctors = repository.countTotalDoctors();
        long currentDoctors = repository.countDoctorsCreatedAfter(currentPeriodMs);
        long previousDoctors = repository.countDoctorsBetween(previousPeriodMs, currentPeriodMs);
        double doctorGrowth = calculateGrowthPercentage(currentDoctors, previousDoctors);
        OverviewMetricsDto.DoctorMetricDto doctorMetricDto = new OverviewMetricsDto.DoctorMetricDto(
                totalDoctors, currentDoctors, doctorGrowth);

        // 3. Booking Metrics
        long totalBookings = repository.countTotalBookings();
        long currentBookings = repository.countBookingsCreatedAfter(currentPeriodMs);
        long previousBookings = repository.countBookingsBetween(previousPeriodMs, currentPeriodMs);
        double bookingGrowth = calculateGrowthPercentage(currentBookings, previousBookings);
        OverviewMetricsDto.BookingMetricDto bookingMetricDto = new OverviewMetricsDto.BookingMetricDto(
                totalBookings, currentBookings, bookingGrowth);

        // 4. Consultation Metrics
        long activeConsultations = repository.countActiveSessions();
        long currentConsultations = repository.countSessionsCreatedAfter(currentPeriodMs);
        long previousConsultations = repository.countSessionsBetween(previousPeriodMs, currentPeriodMs);
        double consultationGrowth = calculateGrowthPercentage(currentConsultations, previousConsultations);
        OverviewMetricsDto.ConsultationMetricDto consultationMetricDto = new OverviewMetricsDto.ConsultationMetricDto(
                activeConsultations, currentConsultations, consultationGrowth);

        return new OverviewMetricsDto(
                patientMetricDto,
                doctorMetricDto,
                bookingMetricDto,
                consultationMetricDto);
    }

    private double calculateGrowthPercentage(long currentCount, long previousCount) {
        if (previousCount == 0) {
            return currentCount > 0 ? 100.0 : 0.0;
        }
        double percentage = ((double) (currentCount - previousCount) / previousCount) * 100;
        return Math.round(percentage * 100.0) / 100.0;
    }
}
