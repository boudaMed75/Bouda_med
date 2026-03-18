package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.admin.AdminDashboardStats;
import bouda.med.company.services.admin.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
@Slf4j
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;

    @GetMapping
    public ResponseEntity<AdminDashboardStats> getDashboardStats() {
        log.info("Request received for admin dashboard stats");
        AdminDashboardStats stats = dashboardService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/charts")
    public ResponseEntity<bouda.med.company.DTO.admin.AdminDashboardCharts> getDashboardCharts() {
        log.info("Request received for admin dashboard charts");
        bouda.med.company.DTO.admin.AdminDashboardCharts charts = dashboardService.getDashboardCharts();
        return ResponseEntity.ok(charts);
    }
}
