package bouda.med.company.DTO.admin;

import lombok.Builder;
import lombok.Data;
import bouda.med.company.models.audit.AuditLog;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class AdminDashboardCharts {
    private List<AuditLog> recentActivity;
    private Map<String, Long> userGrowth;
    private Map<String, Long> taskCompletionRates;
    private Map<String, Long> activeProjects;
    private List<Object[]> dailyActivity;
}
