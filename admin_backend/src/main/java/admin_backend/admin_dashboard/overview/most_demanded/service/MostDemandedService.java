package admin_backend.admin_dashboard.overview.most_demanded.service;

import admin_backend.admin_dashboard.overview.most_demanded.dto.MostDemandedDto;
import admin_backend.admin_dashboard.overview.most_demanded.dto.SpecialityCountDto;
import admin_backend.admin_dashboard.overview.most_demanded.repository.MostDemandedRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MostDemandedService {

    // The 7 specialities shown on the radar chart
    private static final List<String> SPECIALITIES = List.of(
            "General Physician",
            "Gynecology",
            "Pediatrics",
            "Psychiatry",
            "Orthopedics",
            "Cardiology",
            "Neurology");

    private final MostDemandedRepository repository;

    public MostDemandedService(MostDemandedRepository repository) {
        this.repository = repository;
    }

    public MostDemandedDto getMostDemanded(int days) {
        long nowMs = Instant.now().toEpochMilli();
        long periodMs = ChronoUnit.DAYS.getDuration().multipliedBy(days).toMillis();

        long thisPeriodStart = nowMs - periodMs;
        long lastPeriodStart = nowMs - (periodMs * 2);

        List<SpecialityCountDto> specialities = SPECIALITIES.stream()
                .map(spec -> new SpecialityCountDto(
                        spec,
                        repository.countSessionsBySpecialityAndRange(spec, thisPeriodStart, nowMs),
                        repository.countSessionsBySpecialityAndRange(spec, lastPeriodStart, thisPeriodStart)))
                .toList();

        return new MostDemandedDto(specialities);
    }
}
