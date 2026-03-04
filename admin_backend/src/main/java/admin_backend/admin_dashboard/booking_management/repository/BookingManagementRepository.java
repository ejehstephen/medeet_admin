package admin_backend.admin_dashboard.booking_management.repository;

import admin_backend.admin_dashboard.shared.domain.AdminAppointmentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingManagementRepository extends JpaRepository<AdminAppointmentEntity, String> {

        @Query(value = "SELECT " +
                        "  pa.appointment_id           AS appointmentId, " +
                        "  CONCAT(pp.first_name, ' ', pp.last_name) AS patientName, " +
                        "  CONCAT(dp.first_name, ' ', dp.last_name) AS doctorName, " +
                        "  s.session_communication_method           AS bookingType, " +
                        "  pa.appointment_scheduled_at AS scheduledAt, " +
                        "  CASE " +
                        "    WHEN pa.appointment_status = 'Cancelled' THEN 'No-Show' " +
                        "    WHEN pa.appointment_no_of_times_reschedule > 0 THEN 'Rescheduled' " +
                        "    WHEN pa.appointment_status = 'Passed' THEN 'Completed' " +
                        "    ELSE 'Active' " +
                        "  END AS status, " +
                        "  pa.appointment_created_at   AS createdAt " +
                        "FROM provider_appointments pa " +
                        "JOIN profiles pp ON pa.appointment_patient_uid  = pp.uid " +
                        "JOIN profiles dp ON pa.appointment_provider_uid = dp.uid " +
                        "LEFT JOIN sessions s ON pa.appointment_session_id = s.session_id " +
                        "WHERE (:status IS NULL OR pa.appointment_status = :status) " +
                        "  AND (:bookingType IS NULL OR s.session_communication_method = :bookingType) " +
                        "  AND (:search IS NULL OR :search = '' " +
                        "       OR LOWER(CONCAT(pp.first_name, ' ', pp.last_name)) LIKE LOWER(CONCAT('%', :search, '%')) "
                        +
                        "       OR LOWER(CONCAT(dp.first_name, ' ', dp.last_name)) LIKE LOWER(CONCAT('%', :search, '%'))) "
                        +
                        "  AND (:scheduledFrom IS NULL OR pa.appointment_scheduled_at >= :scheduledFrom) " +
                        "  AND (:scheduledTo   IS NULL OR pa.appointment_scheduled_at <= :scheduledTo) " +
                        "  AND (:createdFrom   IS NULL OR pa.appointment_created_at >= :createdFrom) " +
                        "  AND (:createdTo     IS NULL OR pa.appointment_created_at <= :createdTo) " +
                        "ORDER BY pa.appointment_scheduled_at DESC", countQuery = "SELECT COUNT(*) FROM provider_appointments pa "
                                        +
                                        "JOIN profiles pp ON pa.appointment_patient_uid  = pp.uid " +
                                        "JOIN profiles dp ON pa.appointment_provider_uid = dp.uid " +
                                        "LEFT JOIN sessions s ON pa.appointment_session_id = s.session_id " +
                                        "WHERE (:status IS NULL OR pa.appointment_status = :status) " +
                                        "  AND (:bookingType IS NULL OR s.session_communication_method = :bookingType) "
                                        +
                                        "  AND (:search IS NULL OR :search = '' " +
                                        "       OR LOWER(CONCAT(pp.first_name, ' ', pp.last_name)) LIKE LOWER(CONCAT('%', :search, '%')) "
                                        +
                                        "       OR LOWER(CONCAT(dp.first_name, ' ', dp.last_name)) LIKE LOWER(CONCAT('%', :search, '%'))) "
                                        +
                                        "  AND (:scheduledFrom IS NULL OR pa.appointment_scheduled_at >= :scheduledFrom) "
                                        +
                                        "  AND (:scheduledTo   IS NULL OR pa.appointment_scheduled_at <= :scheduledTo) "
                                        +
                                        "  AND (:createdFrom   IS NULL OR pa.appointment_created_at >= :createdFrom) " +
                                        "  AND (:createdTo     IS NULL OR pa.appointment_created_at <= :createdTo)", nativeQuery = true)
        Page<BookingListProjection> findBookings(
                        @Param("status") String status,
                        @Param("bookingType") String bookingType,
                        @Param("search") String search,
                        @Param("scheduledFrom") Long scheduledFrom,
                        @Param("scheduledTo") Long scheduledTo,
                        @Param("createdFrom") Long createdFrom,
                        @Param("createdTo") Long createdTo,
                        Pageable pageable);

        @Query(value = "SELECT " +
                        "  pa.appointment_id                           AS appointmentId, " +
                        "  pa.appointment_status                       AS status, " +
                        "  pa.appointment_scheduled_at                 AS scheduledAt, " +
                        "  pa.appointment_created_at                   AS createdAt, " +
                        "  pa.appointment_no_of_times_reschedule       AS noOfTimesRescheduled, " +
                        "  pa.appointment_patient_uid                  AS patientId, " +
                        "  CONCAT(pp.first_name, ' ', pp.last_name)    AS patientName, " +
                        "  pu.email                                    AS patientEmail, " +
                        "  CONCAT(pp.phone_code, pp.phone_no)          AS patientPhone, " +
                        "  pu.account_status                           AS patientStatus, " +
                        "  s.session_communication_method              AS bookingType, " +
                        "  s.session_duration                          AS sessionDuration, " +
                        "  pa.appointment_provider_uid               AS doctorId, " +
                        "  CONCAT(dp.first_name, ' ', dp.last_name)    AS doctorName, " +
                        "  dp.speciality                               AS doctorSpeciality " +
                        "FROM provider_appointments pa " +
                        "JOIN profiles pp ON pa.appointment_patient_uid  = pp.uid " +
                        "JOIN users    pu ON pa.appointment_patient_uid  = pu.uid " +
                        "JOIN profiles dp ON pa.appointment_provider_uid = dp.uid " +
                        "LEFT JOIN sessions s ON pa.appointment_session_id = s.session_id " +
                        "WHERE pa.appointment_id = :id", nativeQuery = true)
        Optional<BookingDetailProjection> findBookingById(@Param("id") String id);

        @Modifying
        @Transactional
        @Query(value = "UPDATE provider_appointments SET appointment_status = 'Cancelled' WHERE appointment_id = :id", nativeQuery = true)
        int cancelBooking(@Param("id") String id);

        @Modifying
        @Transactional
        @Query(value = "UPDATE provider_appointments " +
                        "SET appointment_scheduled_at = :newScheduledAt, " +
                        "    appointment_no_of_times_reschedule = appointment_no_of_times_reschedule + 1 " +
                        "WHERE appointment_id = :id", nativeQuery = true)
        int rescheduleBooking(@Param("id") String id, @Param("newScheduledAt") Long newScheduledAt);

        // ── Log History ──────────────────────────────────────────────────────────
        // Returns all bookings for a specific patient, ordered newest first.
        // Used for the Log History tab in the booking detail panel.

        @Query(value = "SELECT " +
                        "  pa.appointment_id                           AS appointmentId, " +
                        "  pa.appointment_status                       AS status, " +
                        "  pa.appointment_scheduled_at                 AS scheduledAt, " +
                        "  pa.appointment_created_at                   AS createdAt, " +
                        "  pa.appointment_no_of_times_reschedule       AS noOfTimesRescheduled, " +
                        "  pa.appointment_patient_uid                  AS patientId, " +
                        "  CONCAT(pp.first_name, ' ', pp.last_name)    AS patientName, " +
                        "  pu.email                                    AS patientEmail, " +
                        "  CONCAT(pp.phone_code, pp.phone_no)          AS patientPhone, " +
                        "  pu.account_status                           AS patientStatus, " +
                        "  IFNULL(s.session_communication_method, '')  AS bookingType, " +
                        "  IFNULL(CAST(s.session_duration AS SIGNED), 0) AS sessionDuration, " +
                        "  pa.appointment_provider_uid               AS doctorId, " +
                        "  CONCAT(dp.first_name, ' ', dp.last_name)    AS doctorName, " +
                        "  dp.speciality                               AS doctorSpeciality " +
                        "FROM provider_appointments pa " +
                        "JOIN profiles pp ON pa.appointment_patient_uid  = pp.uid " +
                        "JOIN users    pu ON pa.appointment_patient_uid  = pu.uid " +
                        "JOIN profiles dp ON pa.appointment_provider_uid = dp.uid " +
                        "LEFT JOIN sessions s ON pa.appointment_session_id = s.session_id " +
                        "WHERE pa.appointment_patient_uid = :patientId " +
                        "ORDER BY pa.appointment_created_at DESC", nativeQuery = true)
        List<BookingDetailProjection> findBookingLogHistory(@Param("patientId") String patientId);
}
