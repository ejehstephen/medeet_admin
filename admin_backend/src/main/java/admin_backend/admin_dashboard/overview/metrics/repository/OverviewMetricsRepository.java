package admin_backend.admin_dashboard.overview.metrics.repository;

import admin_backend.admin_dashboard.shared.domain.AdminUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OverviewMetricsRepository extends JpaRepository<AdminUserEntity, String> {

    // --- Patients ---
    @Query("SELECT COUNT(u) FROM AdminUserEntity u WHERE u.userType = 'PATIENT'")
    long countTotalPatients();

    @Query(value = "SELECT COUNT(*) FROM users WHERE user_type = 'PATIENT' AND user_created_at >= :epochMs", nativeQuery = true)
    long countPatientsCreatedAfter(@Param("epochMs") long epochMs);

    @Query(value = "SELECT COUNT(*) FROM users WHERE user_type = 'PATIENT' AND user_created_at >= :from AND user_created_at < :to", nativeQuery = true)
    long countPatientsBetween(@Param("from") long from, @Param("to") long to);

    // --- Doctors ---
    @Query("SELECT COUNT(u) FROM AdminUserEntity u WHERE u.userType = 'PROVIDER'")
    long countTotalDoctors();

    @Query(value = "SELECT COUNT(*) FROM users WHERE user_type = 'PROVIDER' AND user_created_at >= :epochMs", nativeQuery = true)
    long countDoctorsCreatedAfter(@Param("epochMs") long epochMs);

    @Query(value = "SELECT COUNT(*) FROM users WHERE user_type = 'PROVIDER' AND user_created_at >= :from AND user_created_at < :to", nativeQuery = true)
    long countDoctorsBetween(@Param("from") long from, @Param("to") long to);

    // --- Bookings ---
    @Query(value = "SELECT COUNT(*) FROM provider_appointments", nativeQuery = true)
    long countTotalBookings();

    @Query(value = "SELECT COUNT(*) FROM provider_appointments WHERE appointment_created_at >= :epochMs", nativeQuery = true)
    long countBookingsCreatedAfter(@Param("epochMs") long epochMs);

    @Query(value = "SELECT COUNT(*) FROM provider_appointments WHERE appointment_created_at >= :from AND appointment_created_at < :to", nativeQuery = true)
    long countBookingsBetween(@Param("from") long from, @Param("to") long to);

    // --- Consultations ---
    @Query(value = "SELECT COUNT(*) FROM sessions WHERE session_status = 'ACTIVE'", nativeQuery = true)
    long countActiveSessions();

    @Query(value = "SELECT COUNT(*) FROM sessions WHERE session_created_at >= :epochMs", nativeQuery = true)
    long countSessionsCreatedAfter(@Param("epochMs") long epochMs);

    @Query(value = "SELECT COUNT(*) FROM sessions WHERE session_created_at >= :from AND session_created_at < :to", nativeQuery = true)
    long countSessionsBetween(@Param("from") long from, @Param("to") long to);

    // --- Status and Active Bookings ---
    @Query("SELECT COUNT(u) FROM AdminUserEntity u WHERE u.userType = :userType AND u.accountStatus = :status")
    long countByUserTypeAndAccountStatus(@Param("userType") String userType, @Param("status") String status);

    @Query(value = "SELECT COUNT(DISTINCT appointment_patient_uid) FROM provider_appointments WHERE appointment_status IN ('Pending', 'Accepted')", nativeQuery = true)
    long countPatientsWithActiveBookings();

    @Query(value = "SELECT COUNT(*) FROM provider_appointments WHERE appointment_status IN ('Pending', 'Accepted')", nativeQuery = true)
    long countDoctorsWithActiveBookings();

    // --- Actions ---
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @Query("UPDATE AdminUserEntity u SET u.accountStatus = :status WHERE u.uid = :uid AND u.userType = 'PROVIDER'")
    int updateDoctorStatus(@Param("uid") String uid, @Param("status") String status);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @Query("UPDATE AdminUserEntity u SET u.accountStatus = :status WHERE u.uid = :uid AND u.userType = 'PATIENT'")
    int updatePatientStatus(@Param("uid") String uid, @Param("status") String status);
}
