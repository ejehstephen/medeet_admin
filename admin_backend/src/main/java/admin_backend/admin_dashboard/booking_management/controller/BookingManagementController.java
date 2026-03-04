package admin_backend.admin_dashboard.booking_management.controller;

import admin_backend.admin_dashboard.booking_management.dto.BookingDetailDto;
import admin_backend.admin_dashboard.booking_management.dto.BookingListDto;
import admin_backend.admin_dashboard.booking_management.dto.RescheduleRequestDto;
import admin_backend.admin_dashboard.booking_management.service.BookingManagementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/booking-management")
public class BookingManagementController {

    private final BookingManagementService bookingManagementService;

    public BookingManagementController(BookingManagementService bookingManagementService) {
        this.bookingManagementService = bookingManagementService;
    }

    @GetMapping("/list")
    public ResponseEntity<Page<BookingListDto>> getBookingList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String bookingType,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long scheduledFrom,
            @RequestParam(required = false) Long scheduledTo,
            @RequestParam(required = false) Long createdFrom,
            @RequestParam(required = false) Long createdTo) {

        // Cap page size; ORDER BY is in the SQL — Sort.unsorted() avoids native query
        // translation errors
        int safeSize = Math.min(size, 100);
        Pageable pageable = PageRequest.of(page, safeSize, Sort.unsorted());

        return ResponseEntity.ok(
                bookingManagementService.getBookingList(pageable, status, bookingType, search, scheduledFrom,
                        scheduledTo, createdFrom, createdTo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingDetailDto> getBookingDetail(@PathVariable("id") String id) {
        return bookingManagementService.getBookingDetail(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<String> cancelBooking(@PathVariable("id") String id) {
        boolean updated = bookingManagementService.cancelBooking(id);
        if (updated) {
            return ResponseEntity.ok("Booking cancelled successfully.");
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<String> rescheduleBooking(
            @PathVariable("id") String id,
            @RequestBody RescheduleRequestDto body) {
        if (body.newScheduledAt() == null) {
            return ResponseEntity.badRequest().body("newScheduledAt is required.");
        }
        boolean updated = bookingManagementService.rescheduleBooking(id, body.newScheduledAt());
        if (updated) {
            return ResponseEntity.ok("Booking rescheduled successfully.");
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/patient/{patientId}/log-history")
    public ResponseEntity<List<BookingDetailDto>> getBookingLogHistory(
            @PathVariable("patientId") String patientId) {
        return ResponseEntity.ok(bookingManagementService.getBookingLogHistory(patientId));
    }
}
