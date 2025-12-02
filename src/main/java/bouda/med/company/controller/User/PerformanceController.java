package bouda.med.company.controller.User;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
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
import bouda.med.company.encadrantsServices.perfermanceService.PerformanceAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/user/performance")
@RequiredArgsConstructor
@Slf4j
public class PerformanceController {

    private final PerformanceAnalysisService performanceAnalysisService;

    /**
     * Analyse des performances d'un utilisateur sur une période donnée
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<UserPerformanceStats> getUserPerformance(
            @PathVariable String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        log.info("Requête d'analyse des performances pour l'utilisateur {} du {} au {}", userId, startDate, endDate);
        
        UserPerformanceStats stats = performanceAnalysisService.analysePerformanceUtilisateur(userId, startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    /**
     * Analyse des performances d'un projet
     */
    @GetMapping("/project/{projectId}")
    public ResponseEntity<ProjectPerformanceStats> getProjectPerformance(@PathVariable String projectId) {
        log.info("Requête d'analyse des performances du projet {}", projectId);
        
        ProjectPerformanceStats stats = performanceAnalysisService.analysePerformanceProjet(projectId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Analyse des performances d'un module
     */
    @GetMapping("/module/{moduleId}")
    public ResponseEntity<ModulePerformanceStats> getModulePerformance(@PathVariable String moduleId) {
        log.info("Requête d'analyse des performances du module {}", moduleId);
        
        ModulePerformanceStats stats = performanceAnalysisService.analysePerformanceModule(moduleId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Statistiques hebdomadaires d'un utilisateur
     */
    @GetMapping("/user/{userId}/weekly")
    public ResponseEntity<WeeklyStats> getWeeklyStats(@PathVariable String userId) {
        log.info("Requête des statistiques hebdomadaires pour l'utilisateur {}", userId);
        
        WeeklyStats stats = performanceAnalysisService.getWeeklyStats(userId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Analyse des tendances de performance
     */
    @GetMapping("/user/{userId}/trends")
    public ResponseEntity<PerformanceTrends> getPerformanceTrends(
            @PathVariable String userId,
            @RequestParam(defaultValue = "8") int numberOfWeeks) {
        
        log.info("Requête d'analyse des tendances pour l'utilisateur {} sur {} semaines", userId, numberOfWeeks);
        
        PerformanceTrends trends = performanceAnalysisService.analyseTendances(userId, numberOfWeeks);
        return ResponseEntity.ok(trends);
    }

    /**
     * Dashboard complet des performances d'un utilisateur
     */
    @GetMapping("/user/{userId}/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard(@PathVariable String userId) {
        log.info("Requête du dashboard complet pour l'utilisateur {}", userId);
        
        Map<String, Object> dashboard = performanceAnalysisService.getDashboardComplet(userId);
        return ResponseEntity.ok(dashboard);
    }
}