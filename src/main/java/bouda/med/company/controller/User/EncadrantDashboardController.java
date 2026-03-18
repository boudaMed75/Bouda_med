package bouda.med.company.controller.User;

import bouda.med.company.DTO.dashboard.EncadrantDashboardDto;
import bouda.med.company.encadrantsServices.dashboardService.EncadrantDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user/encadrant/dashboard")
@RequiredArgsConstructor
public class EncadrantDashboardController {

    private final EncadrantDashboardService encadrantDashboardService;

    @GetMapping
    public ResponseEntity<EncadrantDashboardDto> getDashboardData() {
        return ResponseEntity.ok(encadrantDashboardService.getFullDashboardData());
    }
}
