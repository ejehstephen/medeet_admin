package admin_backend.admin_dashboard.overview.patient_tracking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import admin_backend.admin_dashboard.overview.patient_tracking.domain.AdminProfileEntity;

@Repository
public interface PatientTrackingRepository extends JpaRepository<AdminProfileEntity, String> {

        @Query(value = """
                        SELECT COUNT(*) FROM profiles
                        WHERE user_type = 'PATIENT'
                          AND gender = :gender
                          AND profile_created_at >= :from
                          AND profile_created_at < :to
                        """, nativeQuery = true)
        long countByGenderAndRange(@Param("gender") String gender,
                        @Param("from") long from,
                        @Param("to") long to);
}
