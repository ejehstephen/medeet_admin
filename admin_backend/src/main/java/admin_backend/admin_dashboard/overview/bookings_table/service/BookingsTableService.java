package admin_backend.admin_dashboard.overview.bookings_table.service;

import admin_backend.admin_dashboard.overview.bookings_table.dto.BookingRowDto;
import admin_backend.admin_dashboard.overview.bookings_table.dto.BookingsTableDto;
import admin_backend.admin_dashboard.overview.bookings_table.repository.BookingRowProjection;
import admin_backend.admin_dashboard.overview.bookings_table.repository.BookingsTableRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingsTableService {

    private final BookingsTableRepository repository;

    public BookingsTableService(BookingsTableRepository repository) {
        this.repository = repository;
    }

    public BookingsTableDto getBookings(int page, int size, int days) {
        long fromMs = Instant.now().minus(days, ChronoUnit.DAYS).toEpochMilli();
        Pageable pageable = PageRequest.of(page, size);

        List<BookingRowDto> rows = repository.findBookings(fromMs, pageable)
                .stream()
                .map(this::toDto)
                .toList();

        long total = repository.countBookings(fromMs);
        return new BookingsTableDto(rows, total);
    }

    private BookingRowDto toDto(BookingRowProjection p) {
        return new BookingRowDto(
                p.getAppointmentId(),
                p.getPatientName(),
                p.getDoctorName(),
                p.getBookingType(),
                p.getScheduledAt(),
                p.getBookingStatus(),
                p.getCreatedAt());
    }
}
