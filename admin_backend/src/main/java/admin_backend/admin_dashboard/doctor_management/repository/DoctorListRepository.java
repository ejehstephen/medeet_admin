package admin_backend.admin_dashboard.doctor_management.repository;

import admin_backend.admin_dashboard.patient_management.domain.PatientProfileEntity;
import admin_backend.admin_dashboard.doctor_management.dto.DoctorListDto;
import admin_backend.admin_dashboard.shared.domain.AdminUserEntity;
import admin_backend.admin_dashboard.shared.domain.AdminAppointmentEntity;
import admin_backend.admin_dashboard.shared.domain.AdminSessionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface DoctorListRepository extends JpaRepository<PatientProfileEntity, String> {

        @Query("SELECT new admin_backend.admin_dashboard.doctor_management.dto.DoctorListDto(" +
                        "u.uid, p.firstName, p.lastName, p.phoneCode, p.phoneNo, u.userCreatedAt, " +
                        "p.speciality, " +
                        "0.0, " +
                        "u.accountStatus) " +
                        "FROM AdminUserEntity u " +
                        "LEFT JOIN PatientProfileEntity p ON u.uid = p.uid " +
                        "WHERE u.userType = :userType " +
                        "AND (:search IS NULL OR :search = '' " +
                        "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
                        "OR LOWER(p.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
                        "OR LOWER(p.lastName) LIKE LOWER(CONCAT('%', :search, '%'))) " +
                        "AND (:status IS NULL OR u.accountStatus = :status) " +
                        "AND (:dateJoinedFrom IS NULL OR u.userCreatedAt >= :dateJoinedFrom) " +
                        "AND (:dateJoinedTo IS NULL OR u.userCreatedAt <= :dateJoinedTo)")
        Page<DoctorListDto> findDoctorsWithDetails(
                        @Param("userType") String userType,
                        @Param("search") String search,
                        @Param("status") String status,
                        @Param("dateJoinedFrom") java.math.BigInteger dateJoinedFrom,
                        @Param("dateJoinedTo") java.math.BigInteger dateJoinedTo,
                        Pageable pageable);

        // ── Profile Detail ────────────────────────────────────────────────────────

        @Query(value = "SELECT " +
                        "  u.uid               AS doctorId, " +
                        "  p.first_name        AS firstName, " +
                        "  p.last_name         AS lastName, " +
                        "  u.email             AS email, " +
                        "  CONCAT(IFNULL(p.phone_code,''), IFNULL(p.phone_no,'')) AS phoneNumber, " +
                        "  p.gender            AS gender, " +
                        "  IFNULL(p.speciality,'')   AS speciality, " +
                        "  IFNULL(p.license_no,'')   AS licenseNo, " +
                        "  IFNULL(p.bio,'')          AS bio, " +
                        "  u.user_created_at   AS dateJoined, " +
                        "  u.account_status    AS status, " +
                        "  u.user_flagged      AS flagged, " +
                        "  (SELECT COUNT(*) FROM sessions s WHERE s.session_provider_uid = u.uid) AS totalConsults " +
                        "FROM users u " +
                        "LEFT JOIN profiles p ON u.uid = p.users_uid " +
                        "WHERE u.uid = :id AND u.user_type = 'Provider'", nativeQuery = true)
        Optional<DoctorDetailProjection> findDoctorById(@Param("id") String id);

        // ── Flag Toggle ───────────────────────────────────────────────────────────

        @Modifying
        @Transactional
        @Query(value = "UPDATE users SET user_flagged = NOT user_flagged WHERE uid = :id", nativeQuery = true)
        int toggleDoctorFlag(@Param("id") String id);
}
