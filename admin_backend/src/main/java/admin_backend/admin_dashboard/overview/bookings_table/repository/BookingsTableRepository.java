package admin_backend.admin_dashboard.overview.bookings_table.repository;

import admin_backend.admin_dashboard.shared.domain.AdminAppointmentEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingsTableRepository extends JpaRepository<AdminAppointmentEntity, String> {

    @Query(value = "SELECT pa.appointment_id AS appointmentId,"
            + " CONCAT(pp.first_name, ' ', pp.last_name) AS patientName,"
            + " CONCAT(dp.first_name, ' ', dp.last_name) AS doctorName,"
            + " s.session_communication_method AS bookingType,"
            + " pa.appointment_scheduled_at AS scheduledAt,"
            + " pa.appointment_status AS bookingStatus,"
            + " pa.appointment_created_at AS createdAt"
            + " FROM provider_appointments pa"
            + " JOIN profiles pp ON pa.appointment_patient_uid = pp.uid"
            + " JOIN profiles dp ON pa.appointment_provider_uid = dp.uid"
            + " LEFT JOIN sessions s ON pa.appointment_session_id = s.session_id"
            + " WHERE pa.appointment_created_at >= :fromMs"
            + " ORDER BY pa.appointment_created_at DESC", countQuery = "SELECT COUNT(*) FROM provider_appointments WHERE appointment_created_at >= :fromMs", nativeQuery = true)
    List<BookingRowProjection> findBookings(@Param("fromMs") long fromMs, Pageable pageable);

    @Query(value = "SELECT COUNT(*) FROM provider_appointments WHERE appointment_created_at >= :fromMs", nativeQuery = true)
    long countBookings(@Param("fromMs") long fromMs);
}
