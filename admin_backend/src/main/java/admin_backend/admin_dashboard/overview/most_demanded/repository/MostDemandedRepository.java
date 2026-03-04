package admin_backend.admin_dashboard.overview.most_demanded.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import admin_backend.admin_dashboard.shared.domain.AdminSessionEntity;

@Repository
public interface MostDemandedRepository extends JpaRepository<AdminSessionEntity, String> {

  // Counts sessions for a specific doctor speciality within an epoch ms range.
  // JOINs sessions → profiles on provider_uid to get the doctor's speciality.
  @Query(value = """
      SELECT COUNT(*)
      FROM sessions s
      JOIN profiles p ON s.session_provider_uid = p.uid
      WHERE p.user_type = 'PROVIDER'
        AND p.speciality = :speciality
        AND s.session_created_at >= :from
        AND s.session_created_at < :to
      """, nativeQuery = true)
  long countSessionsBySpecialityAndRange(@Param("speciality") String speciality,
      @Param("from") long from,
      @Param("to") long to);
}
