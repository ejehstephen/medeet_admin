package admin_backend.admin_dashboard.overview.patient_tracking.dto;

import java.util.List;

public record PatientTrackingDto(
                List<PatientDayDto> days,
                long totalMale,
                long totalFemale) {
}
