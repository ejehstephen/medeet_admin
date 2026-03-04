package admin_backend.admin_dashboard.consultation_management.repository;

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
public interface ConsultationManagementRepository extends JpaRepository<AdminSessionEntity, String> {

        // ── Metrics ──────────────────────────────────────────────────────────────

        @Query(value = "SELECT COUNT(*) FROM sessions", nativeQuery = true)
        long countTotal();

        @Query(value = "SELECT COUNT(*) FROM sessions WHERE session_status = 'Passed'", nativeQuery = true)
        long countCompleted();

        @Query(value = "SELECT COUNT(*) FROM sessions WHERE session_status = 'Accepted'", nativeQuery = true)
        long countOngoing();

        @Query(value = "SELECT COUNT(*) FROM sessions WHERE session_status = 'Cancelled'", nativeQuery = true)
        long countNoShow();

        // ── List ─────────────────────────────────────────────────────────────────

        @Query(value = "SELECT " +
                        "  s.session_id                                               AS sessionId, " +
                        "  CONCAT(pp.first_name, ' ', pp.last_name)                   AS patientName, " +
                        "  CONCAT(dp.first_name, ' ', dp.last_name)                   AS doctorName, " +
                        "  IFNULL(s.session_communication_method, '')                  AS consultType, " +
                        "  s.session_created_at                                        AS startTime, " +
                        "  s.session_updated_at                                        AS endTime, " +
                        "  IFNULL(s.session_duration, 0)                               AS duration, " +
                        "  CASE " +
                        "    WHEN s.session_status = 'Cancelled' THEN 'No-Show' " +
                        "    WHEN s.session_status = 'Passed'    THEN 'Completed' " +
                        "    ELSE 'Ongoing' " +
                        "  END                                                         AS status, " +
                        "  s.session_flagged                                           AS flagged " +
                        "FROM sessions s " +
                        "JOIN profiles pp ON s.session_uid          = pp.uid " +
                        "JOIN profiles dp ON s.session_provider_uid = dp.uid " +
                        "WHERE " +
                        "  (:statusRaw IS NULL OR s.session_status = :statusRaw) " +
                        "  AND (:consultType IS NULL OR s.session_communication_method = :consultType) " +
                        "  AND (:search IS NULL OR :search = '' " +
                        "       OR LOWER(CONCAT(pp.first_name, ' ', pp.last_name)) LIKE LOWER(CONCAT('%', :search, '%')) "
                        +
                        "       OR LOWER(CONCAT(dp.first_name, ' ', dp.last_name)) LIKE LOWER(CONCAT('%', :search, '%'))) "
                        +
                        "  AND (:startedFrom IS NULL OR s.session_created_at >= :startedFrom) " +
                        "  AND (:startedTo   IS NULL OR s.session_created_at <= :startedTo) " +
                        "ORDER BY s.session_created_at DESC", countQuery = "SELECT COUNT(*) FROM sessions s " +
                                        "JOIN profiles pp ON s.session_uid          = pp.uid " +
                                        "JOIN profiles dp ON s.session_provider_uid = dp.uid " +
                                        "WHERE " +
                                        "  (:statusRaw IS NULL OR s.session_status = :statusRaw) " +
                                        "  AND (:consultType IS NULL OR s.session_communication_method = :consultType) "
                                        +
                                        "  AND (:search IS NULL OR :search = '' " +
                                        "       OR LOWER(CONCAT(pp.first_name, ' ', pp.last_name)) LIKE LOWER(CONCAT('%', :search, '%')) "
                                        +
                                        "       OR LOWER(CONCAT(dp.first_name, ' ', dp.last_name)) LIKE LOWER(CONCAT('%', :search, '%'))) "
                                        +
                                        "  AND (:startedFrom IS NULL OR s.session_created_at >= :startedFrom) " +
                                        "  AND (:startedTo   IS NULL OR s.session_created_at <= :startedTo)", nativeQuery = true)
        Page<ConsultationListProjection> findConsultations(
                        @Param("statusRaw") String statusRaw,
                        @Param("consultType") String consultType,
                        @Param("search") String search,
                        @Param("startedFrom") Long startedFrom,
                        @Param("startedTo") Long startedTo,
                        Pageable pageable);

        // ── Detail ────────────────────────────────────────────────────────────────

        @Query(value = "SELECT " +
                        "  s.session_id                                                  AS sessionId, " +
                        "  CASE " +
                        "    WHEN s.session_status = 'Cancelled' THEN 'No-Show' " +
                        "    WHEN s.session_status = 'Passed'    THEN 'Completed' " +
                        "    ELSE 'Ongoing' " +
                        "  END                                                           AS status, " +
                        "  IFNULL(s.session_communication_method, '')                    AS consultType, " +
                        "  IFNULL(s.session_duration, 0)                                 AS duration, " +
                        "  s.session_created_at                                          AS startTime, " +
                        "  s.session_updated_at                                          AS endTime, " +
                        "  s.session_uid                                                 AS patientId, " +
                        "  CONCAT(pp.first_name, ' ', pp.last_name)                      AS patientName, " +
                        "  IFNULL(pp.email, '')                                           AS patientEmail, " +
                        "  CONCAT(IFNULL(pp.phone_code,''), IFNULL(pp.phone_no,''))      AS patientPhone, " +
                        "  s.session_provider_uid                                         AS doctorId, " +
                        "  CONCAT(dp.first_name, ' ', dp.last_name)                      AS doctorName, " +
                        "  IFNULL(dp.speciality, '')                                      AS doctorSpeciality, " +
                        "  s.session_flagged                                              AS flagged " +
                        "FROM sessions s " +
                        "JOIN profiles pp ON s.session_uid          = pp.uid " +
                        "JOIN profiles dp ON s.session_provider_uid = dp.uid " +
                        "WHERE s.session_id = :id", nativeQuery = true)
        Optional<ConsultationDetailProjection> findConsultationById(@Param("id") String id);

        // ── Flag Toggle ───────────────────────────────────────────────────────────

        @Modifying
        @Transactional
        @Query(value = "UPDATE sessions SET session_flagged = NOT session_flagged WHERE session_id = :id", nativeQuery = true)
        int toggleFlag(@Param("id") String id);
}
