package bouda.med.company.DTO.admin;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

@Data
@Builder
public class AdminDashboardStats {
    private long totalUsers;
    private long totalProjects;
    private long totalTasks;
    private long totalModules;
    private long totalSeances;
    private long totalRenions;
    private long totalSousModules;
    private Map<LocalDate, Long> tasksPerDay;
    private Map<String, Long> projectStatusDistribution;
}
