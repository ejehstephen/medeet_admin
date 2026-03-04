package admin_backend.admin_dashboard.overview.most_demanded.dto;

public record SpecialityCountDto(
        String speciality,
        long thisWeek,
        long lastWeek) {
}
