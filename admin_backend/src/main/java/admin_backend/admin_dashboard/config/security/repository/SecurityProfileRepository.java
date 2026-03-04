package admin_backend.admin_dashboard.config.security.repository;

import admin_backend.admin_dashboard.config.security.domain.SecurityProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SecurityProfileRepository extends JpaRepository<SecurityProfileEntity, String> {
}
