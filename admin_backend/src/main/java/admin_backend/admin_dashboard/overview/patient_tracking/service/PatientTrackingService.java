package admin_backend.admin_dashboard.overview.patient_tracking.service;

import admin_backend.admin_dashboard.overview.patient_tracking.dto.PatientDayDto;
import admin_backend.admin_dashboard.overview.patient_tracking.dto.PatientTrackingDto;
import admin_backend.admin_dashboard.overview.patient_tracking.repository.PatientTrackingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PatientTrackingService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String MALE = "MALE";
    private static final String FEMALE = "FEMALE";

    private final PatientTrackingRepository profileRepository;

    public PatientTrackingService(PatientTrackingRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public PatientTrackingDto getPatientTracking(int days) {
        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.DAYS).plusDays(1);

        List<PatientDayDto> result = new ArrayList<>();
        long totalMale = 0;
        long totalFemale = 0;

        for (int i = days - 1; i >= 0; i--) {
            ZonedDateTime dayEnd = now.minusDays(i);
            ZonedDateTime dayStart = dayEnd.minusDays(1);

            long fromMs = dayStart.toInstant().toEpochMilli();
            long toMs = dayEnd.toInstant().toEpochMilli();

            long male = profileRepository.countByGenderAndRange(MALE, fromMs, toMs);
            long female = profileRepository.countByGenderAndRange(FEMALE, fromMs, toMs);

            String dayLabel = dayStart.getDayOfWeek().getDisplayName(
                    java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH);
            String dateLabel = dayStart.format(DATE_FORMAT);

            result.add(new PatientDayDto(dayLabel, dateLabel, male, female));
            totalMale += male;
            totalFemale += female;
        }

        return new PatientTrackingDto(result, totalMale, totalFemale);
    }
}
