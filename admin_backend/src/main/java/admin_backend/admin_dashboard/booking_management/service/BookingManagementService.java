package admin_backend.admin_dashboard.booking_management.service;

import admin_backend.admin_dashboard.booking_management.dto.BookingDetailDto;
import admin_backend.admin_dashboard.booking_management.dto.BookingListDto;
import admin_backend.admin_dashboard.booking_management.repository.BookingDetailProjection;
import admin_backend.admin_dashboard.booking_management.repository.BookingListProjection;
import admin_backend.admin_dashboard.booking_management.repository.BookingManagementRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookingManagementService {

    private final BookingManagementRepository repository;

    public BookingManagementService(BookingManagementRepository repository) {
        this.repository = repository;
    }

    public Page<BookingListDto> getBookingList(
            Pageable pageable, String status, String bookingType,
            String search, Long scheduledFrom, Long scheduledTo,
            Long createdFrom, Long createdTo) {
        return repository
                .findBookings(status, bookingType, search, scheduledFrom, scheduledTo, createdFrom, createdTo, pageable)
                .map(this::toListDto);
    }

    public Optional<BookingDetailDto> getBookingDetail(String id) {
        return repository.findBookingById(id).map(this::toDetailDto);
    }

    public boolean cancelBooking(String id) {
        return repository.cancelBooking(id) > 0;
    }

    public boolean rescheduleBooking(String id, Long newScheduledAt) {
        return repository.rescheduleBooking(id, newScheduledAt) > 0;
    }

    // Log History: returns all bookings for the same patient as the given booking
    public List<BookingDetailDto> getBookingLogHistory(String patientId) {
        return repository.findBookingLogHistory(patientId)
                .stream()
                .map(this::toDetailDto)
                .toList();
    }

    private BookingListDto toListDto(BookingListProjection p) {
        return new BookingListDto(
                p.getAppointmentId(),
                p.getPatientName(),
                p.getDoctorName(),
                p.getBookingType(),
                p.getScheduledAt(),
                p.getStatus(),
                p.getCreatedAt());
    }

    private BookingDetailDto toDetailDto(BookingDetailProjection p) {
        return new BookingDetailDto(
                p.getAppointmentId(),
                p.getStatus(),
                p.getScheduledAt(),
                p.getCreatedAt(),
                p.getNoOfTimesRescheduled(),
                p.getPatientId(),
                p.getPatientName(),
                p.getPatientEmail(),
                p.getPatientPhone(),
                p.getPatientStatus(),
                p.getBookingType(),
                p.getSessionDuration(),
                p.getDoctorId(),
                p.getDoctorName(),
                p.getDoctorSpeciality());
    }
}
