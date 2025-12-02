package bouda.med.company.controller.Admin;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import bouda.med.company.DTO.perfermance.ModulePerformanceStats;
import bouda.med.company.DTO.perfermance.PerformanceTrends;
import bouda.med.company.DTO.perfermance.ProjectPerformanceStats;
import bouda.med.company.DTO.perfermance.UserPerformanceStats;
import bouda.med.company.DTO.perfermance.WeeklyStats;
import bouda.med.company.encadrantsServices.perfermanceService.PerformanceAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Contrôleur Admin pour l'analyse des performances
 * Accès complet à toutes les données de performance
 */
@RestController
@RequestMapping("/api/v1/admin/performance")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class AdminPerformanceController {

    private final PerformanceAccessService performanceAccessService;

    /**
     * Analyse des performances d'un utilisateur spécifique
     * Admin peut analyser n'importe quel utilisateur
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<UserPerformanceStats> getUserPerformance(
            @PathVariable String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        log.info("Admin - Analyse des performances pour l'utilisateur {} du {} au {}", userId, startDate, endDate);
        
        UserPerformanceStats stats = performanceAccessService.analysePerformanceUtilisateur(userId, startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    /**
     * Analyse des performances d'un projet spécifique
     * Admin peut analyser n'importe quel projet
     */
    @GetMapping("/project/{projectId}")
    public ResponseEntity<ProjectPerformanceStats> getProjectPerformance(@PathVariable String projectId) {
        log.info("Admin - Analyse des performances du projet {}", projectId);
        
        ProjectPerformanceStats stats = performanceAccessService.analysePerformanceProjet(projectId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Analyse des performances d'un module spécifique
     * Admin peut analyser n'importe quel module
     */
    @GetMapping("/module/{moduleId}")
    public ResponseEntity<ModulePerformanceStats> getModulePerformance(@PathVariable String moduleId) {
        log.info("Admin - Analyse des performances du module {}", moduleId);
        
        ModulePerformanceStats stats = performanceAccessService.analysePerformanceModule(moduleId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Statistiques hebdomadaires d'un utilisateur
     */
    @GetMapping("/user/{userId}/weekly")
    public ResponseEntity<WeeklyStats> getWeeklyStats(@PathVariable String userId) {
        log.info("Admin - Statistiques hebdomadaires pour l'utilisateur {}", userId);
        
        WeeklyStats stats = performanceAccessService.getWeeklyStats(userId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Analyse des tendances de performance d'un utilisateur
     */
    @GetMapping("/user/{userId}/trends")
    public ResponseEntity<PerformanceTrends> getPerformanceTrends(
            @PathVariable String userId,
            @RequestParam(defaultValue = "8") int numberOfWeeks) {
        
        log.info("Admin - Analyse des tendances pour l'utilisateur {} sur {} semaines", userId, numberOfWeeks);
        
        PerformanceTrends trends = performanceAccessService.analyseTendances(userId, numberOfWeeks);
        return ResponseEntity.ok(trends);
    }

    /**
     * Dashboard complet des performances d'un utilisateur
     */
    @GetMapping("/user/{userId}/dashboard")
    public ResponseEntity<Map<String, Object>> getUserDashboard(@PathVariable String userId) {
        log.info("Admin - Dashboard complet pour l'utilisateur {}", userId);
        
        Map<String, Object> dashboard = performanceAccessService.getDashboardComplet(userId);
        return ResponseEntity.ok(dashboard);
    }

    /**
     * Vue d'ensemble de tous les projets - performances
     * Seuls les admins peuvent voir cette vue globale
     */
    @GetMapping("/projects/overview")
    public ResponseEntity<List<ProjectPerformanceStats>> getAllProjectsPerformance() {
        log.info("Admin - Vue d'ensemble des performances de tous les projets");
        
        List<ProjectPerformanceStats> projectsStats = performanceAccessService.getAllAccessibleProjectsPerformance();
        return ResponseEntity.ok(projectsStats);
    }

    /**
     * Vue d'ensemble de tous les modules - performances
     * Seuls les admins peuvent voir cette vue globale
     */
    @GetMapping("/modules/overview")
    public ResponseEntity<List<ModulePerformanceStats>> getAllModulesPerformance() {
        log.info("Admin - Vue d'ensemble des performances de tous les modules");
        
        List<ModulePerformanceStats> modulesStats = performanceAccessService.getAllAccessibleModulesPerformance();
        return ResponseEntity.ok(modulesStats);
    }

    /**
     * Statistiques globales de performance du système
     * Endpoint exclusif aux admins pour une vue d'ensemble complète
     */
    @GetMapping("/system/overview")
    public ResponseEntity<Map<String, Object>> getSystemPerformanceOverview() {
        log.info("Admin - Vue d'ensemble des performances du système");
        
        Map<String, Object> systemStats = Map.of(
            "totalProjects", performanceAccessService.getAllAccessibleProjectsPerformance().size(),
            "totalModules", performanceAccessService.getAllAccessibleModulesPerformance().size(),
            "projects", performanceAccessService.getAllAccessibleProjectsPerformance(),
            "modules", performanceAccessService.getAllAccessibleModulesPerformance()
        );
        
        return ResponseEntity.ok(systemStats);
    }
}