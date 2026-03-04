package admin_backend.admin_dashboard.doctor_management.service;

import admin_backend.admin_dashboard.doctor_management.dto.DoctorDetailDto;
import admin_backend.admin_dashboard.doctor_management.dto.DoctorListDto;
import admin_backend.admin_dashboard.doctor_management.dto.DoctorMetricsDto;
import admin_backend.admin_dashboard.doctor_management.repository.DoctorListRepository;
import admin_backend.admin_dashboard.overview.metrics.repository.OverviewMetricsRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class DoctorManagementService {

    private final DoctorListRepository repository;
    private final OverviewMetricsRepository adminUserRepository;

    public DoctorManagementService(DoctorListRepository repository, OverviewMetricsRepository adminUserRepository) {
        this.repository = repository;
        this.adminUserRepository = adminUserRepository;
    }

    public DoctorMetricsDto getDoctorMetrics() {
        long totalDoctors = adminUserRepository.countTotalDoctors();
        long activeDoctors = adminUserRepository.countByUserTypeAndAccountStatus("PROVIDER", "ACCOUNT_ACTIVE");
        long suspendedAccounts = adminUserRepository.countByUserTypeAndAccountStatus("PROVIDER", "ACCOUNT_LOCK");
        long doctorsWithActiveBookings = adminUserRepository.countDoctorsWithActiveBookings();

        return new DoctorMetricsDto(
                totalDoctors,
                activeDoctors,
                suspendedAccounts,
                doctorsWithActiveBookings);
    }

    public Page<DoctorListDto> getDoctorList(Pageable pageable, String search, String status,
            java.math.BigInteger dateJoinedFrom, java.math.BigInteger dateJoinedTo) {
        return repository.findDoctorsWithDetails("PROVIDER", search, status, dateJoinedFrom, dateJoinedTo,
                pageable);
    }

    public boolean suspendDoctor(String doctorId) {
        return adminUserRepository.updateDoctorStatus(doctorId, "ACCOUNT_LOCK") > 0;
    }

    public boolean activateDoctor(String doctorId) {
        return adminUserRepository.updateDoctorStatus(doctorId, "ACCOUNT_ACTIVE") > 0;
    }

    public Optional<DoctorDetailDto> getDoctorDetail(String id) {
        return repository.findDoctorById(id).map(p -> new DoctorDetailDto(
                p.getDoctorId(), p.getFirstName(), p.getLastName(), p.getEmail(),
                p.getPhoneNumber(), p.getGender(), p.getSpeciality(), p.getLicenseNo(),
                p.getBio(), p.getDateJoined(), p.getStatus(),
                Boolean.TRUE.equals(p.getFlagged()),
                p.getTotalConsults()));
    }

    public boolean flagDoctor(String id) {
        return repository.toggleDoctorFlag(id) > 0;
    }
}
