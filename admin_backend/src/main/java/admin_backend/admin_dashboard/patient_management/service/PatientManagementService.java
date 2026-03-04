package admin_backend.admin_dashboard.patient_management.service;

import admin_backend.admin_dashboard.patient_management.dto.PatientDetailDto;
import admin_backend.admin_dashboard.patient_management.dto.PatientListDto;
import admin_backend.admin_dashboard.patient_management.dto.PatientMetricsDto;
import admin_backend.admin_dashboard.overview.metrics.repository.OverviewMetricsRepository;
import admin_backend.admin_dashboard.patient_management.repository.PatientListRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PatientManagementService {

    private final PatientListRepository repository;
    private final OverviewMetricsRepository adminUserRepository;

    public PatientManagementService(PatientListRepository repository, OverviewMetricsRepository adminUserRepository) {
        this.repository = repository;
        this.adminUserRepository = adminUserRepository;
    }

    public PatientMetricsDto getPatientMetrics() {
        long totalPatients = adminUserRepository.countTotalPatients();
        long activePatients = adminUserRepository.countByUserTypeAndAccountStatus("PATIENT", "ACCOUNT_ACTIVE");
        long suspendedAccounts = adminUserRepository.countByUserTypeAndAccountStatus("PATIENT", "ACCOUNT_LOCK");
        long patientsWithActiveBookings = adminUserRepository.countPatientsWithActiveBookings();

        return new PatientMetricsDto(
                totalPatients,
                activePatients,
                suspendedAccounts,
                patientsWithActiveBookings);
    }

    public Page<PatientListDto> getPatientList(Pageable pageable, String search, String status,
            java.math.BigInteger dateJoinedFrom, java.math.BigInteger dateJoinedTo, Boolean hasActiveBooking) {
        return repository.findPatientsWithDetails("PATIENT", search, status, dateJoinedFrom, dateJoinedTo,
                hasActiveBooking, pageable);
    }

    public boolean suspendPatient(String patientId) {
        return adminUserRepository.updatePatientStatus(patientId, "ACCOUNT_LOCK") > 0;
    }

    public boolean activatePatient(String patientId) {
        return adminUserRepository.updatePatientStatus(patientId, "ACCOUNT_ACTIVE") > 0;
    }

    public Optional<PatientDetailDto> getPatientDetail(String id) {
        return repository.findPatientById(id).map(p -> new PatientDetailDto(
                p.getPatientId(), p.getFirstName(), p.getLastName(), p.getEmail(),
                p.getPhoneNumber(), p.getGender(), p.getDob(), p.getAddress(),
                p.getDateJoined(), p.getStatus(),
                Boolean.TRUE.equals(p.getFlagged()),
                p.getTotalBookings(), p.getTotalConsults()));
    }

    public boolean flagPatient(String id) {
        return repository.togglePatientFlag(id) > 0;
    }
}
