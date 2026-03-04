package admin_backend.admin_dashboard.overview.bookings_table.dto;

import java.util.List;

public record BookingsTableDto(
        List<BookingRowDto> bookings,
        long total) {
}
