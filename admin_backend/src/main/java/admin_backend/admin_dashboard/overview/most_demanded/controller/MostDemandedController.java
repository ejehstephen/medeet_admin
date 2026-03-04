package admin_backend.admin_dashboard.overview.most_demanded.controller;

import admin_backend.admin_dashboard.overview.most_demanded.dto.MostDemandedDto;
import admin_backend.admin_dashboard.overview.most_demanded.service.MostDemandedService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
public class MostDemandedController {

    private final MostDemandedService mostDemandedService;

    public MostDemandedController(MostDemandedService mostDemandedService) {
        this.mostDemandedService = mostDemandedService;
    }

    @GetMapping("/most-demanded")
    public ResponseEntity<MostDemandedDto> getMostDemanded(
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(mostDemandedService.getMostDemanded(days));
    }
}
