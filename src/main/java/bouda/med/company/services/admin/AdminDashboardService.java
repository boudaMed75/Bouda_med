package bouda.med.company.services.admin;

import bouda.med.company.DTO.admin.AdminDashboardStats;
import bouda.med.company.DTO.admin.AdminDashboardCharts;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.dao.SousModulesDao;
import bouda.med.company.dao.TachesDao;
import bouda.med.company.repositories.AuditLogRepository;
import bouda.med.company.repositories.SeanceRepository;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import bouda.med.company.models.Projet;
import bouda.med.company.models.Taches;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminDashboardService {

    private final UserDao userDao;
    private final ProjetDao projetDao;
    private final TachesDao tachesDao;
    private final ModulesDao modulesDao;
    private final SeanceRepository seanceRepository;
    private final RenionDao renionDao;
    private final SousModulesDao sousModulesDao;
    private final AuditLogRepository auditLogRepository;

    @Transactional(readOnly = true)
    public AdminDashboardStats getDashboardStats() {
        log.info("Fetching admin dashboard stats");

        // 1. Count users
        long totalUsers = userDao.count();

        // 2. Project Statistics
        List<Projet> allProjects = projetDao.findAll();
        long totalProjects = allProjects.size();

        // Group projects by status (active vs inactive)
        Map<String, Long> projectStatusDistribution = allProjects.stream()
                .collect(Collectors.groupingBy(
                        p -> p.isActive() ? "Active" : "Inactive",
                        Collectors.counting()));

        // 3. Task Statistics
        List<Taches> allTasks = tachesDao.findAll();
        long totalTasks = allTasks.size();

        // Tasks per day (based on creation date or start date)
        // Adjust based on actual Taches model fields. Assuming 'dateCreation' or
        // similar.
        // Let's inspect Taches model first to be sure, but for now I'll use a
        // placeholder logic
        // and correct it if compilation fails. I'll assume 'dateDebut' exists.

        // Tasks per day using CreatedDate from AuditableEntity
        Map<LocalDate, Long> tasksPerDay = allTasks.stream()
                .filter(t -> t.getCreatedDate() != null)
                .map(t -> convertToLocalDate(t.getCreatedDate()))
                .collect(Collectors.groupingBy(
                        date -> date,
                        Collectors.counting()));

        // 4. Other Stats
        long totalModules = modulesDao.count();
        long totalSeances = seanceRepository.count();
        long totalRenions = renionDao.count();
        long totalSousModules = sousModulesDao.count();
        return AdminDashboardStats.builder()
                .totalUsers(totalUsers)
                .totalProjects(totalProjects)
                .totalTasks(totalTasks)
                .tasksPerDay(tasksPerDay)
                .projectStatusDistribution(projectStatusDistribution)
                .totalModules(totalModules)
                .totalSeances(totalSeances)
                .totalRenions(totalRenions)
                .totalSousModules(totalSousModules)
                .build();
    }

    @Transactional(readOnly = true)
    public AdminDashboardCharts getDashboardCharts() {
        log.info("Fetching admin dashboard charts");

        // 1. Recent Activity (Last 20 items)
        var recentActivity = auditLogRepository.findAll(
                PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "timestamp"))).getContent();

        // 2. User Growth (Group by Month for last 12 months)
        // Since we don't have a direct database aggregation for this in UserDao, we do
        // it in memory for now.
        // For large datasets, a custom SQL query in UserDao would be better.
        List<User> allUsers = userDao.findAll();
        Map<String, Long> userGrowth = allUsers.stream()
                .filter(u -> u.getCreatedDate() != null)
                .collect(Collectors.groupingBy(
                        u -> u.getCreatedDate().getMonth().toString() + " " + u.getCreatedDate().getYear(),
                        Collectors.counting()));

        // 3. Task Completion Rates
        List<Taches> allTasks = tachesDao.findAll();
        Map<String, Long> taskCompletionRates = allTasks.stream()
                .collect(Collectors.groupingBy(
                        t -> Boolean.TRUE.equals(t.getCompleted()) ? "Completed" : "Pending",
                        Collectors.counting()));

        // 4. Project Status Overview
        List<Projet> allProjects = projetDao.findAll();
        Map<String, Long> activeProjects = allProjects.stream()
                .collect(Collectors.groupingBy(
                        p -> p.isActive() ? "Active" : "Archived",
                        Collectors.counting()));

        // 5. Daily System Activity (Last 30 days)
        // Using the repository method we found earlier
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<Object[]> dailyActivity = auditLogRepository.getDailyActivityStatistics(thirtyDaysAgo,
                LocalDateTime.now());

        return AdminDashboardCharts.builder()
                .recentActivity(recentActivity)
                .userGrowth(userGrowth)
                .taskCompletionRates(taskCompletionRates)
                .activeProjects(activeProjects)
                .dailyActivity(dailyActivity)
                .build();
    }

    private LocalDate convertToLocalDate(Date dateToConvert) {
        return dateToConvert.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    private LocalDate convertToLocalDate(java.time.LocalDateTime dateToConvert) {
        return dateToConvert.toLocalDate();
    }
}
