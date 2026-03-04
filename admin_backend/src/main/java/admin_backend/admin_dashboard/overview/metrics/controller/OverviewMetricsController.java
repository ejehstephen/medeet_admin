package admin_backend.admin_dashboard.overview.metrics.controller;

import admin_backend.admin_dashboard.overview.metrics.dto.OverviewMetricsDto;
import admin_backend.admin_dashboard.overview.metrics.service.OverviewMetricsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
public class OverviewMetricsController {

    private final OverviewMetricsService overviewMetricsService;

    public OverviewMetricsController(OverviewMetricsService overviewMetricsService) {
        this.overviewMetricsService = overviewMetricsService;
    }

    @GetMapping("/metrics")
    public ResponseEntity<OverviewMetricsDto> getUnifiedMetrics(@RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(overviewMetricsService.getUnifiedMetrics(days));
    }
}
