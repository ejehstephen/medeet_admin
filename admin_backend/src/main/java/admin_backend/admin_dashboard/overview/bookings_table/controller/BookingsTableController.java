package admin_backend.admin_dashboard.overview.bookings_table.controller;

import admin_backend.admin_dashboard.overview.bookings_table.dto.BookingsTableDto;
import admin_backend.admin_dashboard.overview.bookings_table.service.BookingsTableService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
public class BookingsTableController {

    private final BookingsTableService bookingsTableService;

    public BookingsTableController(BookingsTableService bookingsTableService) {
        this.bookingsTableService = bookingsTableService;
    }

    @GetMapping("/bookings-table")
    public ResponseEntity<BookingsTableDto> getBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(bookingsTableService.getBookings(page, size, days));
    }
}
