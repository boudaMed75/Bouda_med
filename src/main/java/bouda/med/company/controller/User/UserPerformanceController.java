package bouda.med.company.controller.User;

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
import bouda.med.company.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Contrôleur User pour l'analyse des performances avec contrôle d'accès par rôle
 * - Chef de projet: Accès aux performances de ses projets et utilisateurs associés
 * - Encadrant: Accès uniquement à ses propres performances et modules
 */
@RestController
@RequestMapping("/api/user/performance")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@Tag(name = "Gestion des performances utilisateur", description = "Endpoints pour l'analyse des performances avec contrôle d'accès par rôle")
@SecurityRequirement(name = "bearerAuth")
public class UserPerformanceController {

    private final PerformanceAccessService performanceAccessService;
    private final SecurityUtils securityUtils;

    /**
     * Analyse des performances d'un utilisateur avec vérification d'accès
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Analyser les performances d'un utilisateur", description = "Chef de projet peut analyser ses utilisateurs, sinon accès uniquement à ses propres données")
    public ResponseEntity<UserPerformanceStats> getUserPerformance(
            @PathVariable String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Utilisateur {} - Analyse des performances pour l'utilisateur {} du {} au {}", 
                currentUserId, userId, startDate, endDate);
        
        UserPerformanceStats stats = performanceAccessService.analysePerformanceUtilisateur(userId, startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    /**
     * Mes propres performances - Raccourci pour l'utilisateur connecté
     */
    @GetMapping("/my-performance")
    @Operation(summary = "Analyser mes propres performances", description = "Obtenir ses propres statistiques de performance sur une période donnée")
    public ResponseEntity<UserPerformanceStats> getMyPerformance(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Analyse de mes propres performances par l'utilisateur {}", currentUserId);
        
        UserPerformanceStats stats = performanceAccessService.analysePerformanceUtilisateur(currentUserId, startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    /**
     * Analyse des performances d'un projet
     */
    @GetMapping("/project/{projectId}")
    @Operation(summary = "Analyser les performances d'un projet", description = "Chef de projet peut analyser ses projets, encadrants n'ont pas accès")
    public ResponseEntity<ProjectPerformanceStats> getProjectPerformance(@PathVariable String projectId) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Utilisateur {} - Analyse des performances du projet {}", currentUserId, projectId);
        
        ProjectPerformanceStats stats = performanceAccessService.analysePerformanceProjet(projectId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Analyse des performances d'un module
     */
    @GetMapping("/module/{moduleId}")
    @Operation(summary = "Analyser les performances d'un module", description = "Chef de projet et encadrant peuvent analyser leurs modules")
    public ResponseEntity<ModulePerformanceStats> getModulePerformance(@PathVariable String moduleId) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Utilisateur {} - Analyse des performances du module {}", currentUserId, moduleId);
        
        ModulePerformanceStats stats = performanceAccessService.analysePerformanceModule(moduleId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Statistiques hebdomadaires d'un utilisateur
     */
    @GetMapping("/user/{userId}/weekly")
    @Operation(summary = "Statistiques hebdomadaires d'un utilisateur", description = "Obtenir les statistiques de la semaine courante pour un utilisateur")
    public ResponseEntity<WeeklyStats> getWeeklyStats(@PathVariable String userId) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Utilisateur {} - Statistiques hebdomadaires pour l'utilisateur {}", currentUserId, userId);
        
        WeeklyStats stats = performanceAccessService.getWeeklyStats(userId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Mes statistiques hebdomadaires - Raccourci
     */
    @GetMapping("/my-weekly")
    @Operation(summary = "Mes statistiques hebdomadaires", description = "Obtenir ses propres statistiques de la semaine courante")
    public ResponseEntity<WeeklyStats> getMyWeeklyStats() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Mes statistiques hebdomadaires - utilisateur {}", currentUserId);
        
        WeeklyStats stats = performanceAccessService.getWeeklyStats(currentUserId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Analyse des tendances de performance
     */
    @GetMapping("/user/{userId}/trends")
    @Operation(summary = "Analyser les tendances de performance", description = "Analyser l'évolution des performances sur plusieurs semaines")
    public ResponseEntity<PerformanceTrends> getPerformanceTrends(
            @PathVariable String userId,
            @RequestParam(defaultValue = "8") int numberOfWeeks) {
        
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Utilisateur {} - Analyse des tendances pour l'utilisateur {} sur {} semaines", 
                currentUserId, userId, numberOfWeeks);
        
        PerformanceTrends trends = performanceAccessService.analyseTendances(userId, numberOfWeeks);
        return ResponseEntity.ok(trends);
    }

    /**
     * Mes tendances de performance - Raccourci
     */
    @GetMapping("/my-trends")
    @Operation(summary = "Mes tendances de performance", description = "Analyser l'évolution de ses propres performances")
    public ResponseEntity<PerformanceTrends> getMyPerformanceTrends(
            @RequestParam(defaultValue = "8") int numberOfWeeks) {
        
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Mes tendances de performance - utilisateur {} sur {} semaines", currentUserId, numberOfWeeks);
        
        PerformanceTrends trends = performanceAccessService.analyseTendances(currentUserId, numberOfWeeks);
        return ResponseEntity.ok(trends);
    }

    /**
     * Dashboard complet des performances
     */
    @GetMapping("/user/{userId}/dashboard")
    @Operation(summary = "Dashboard complet d'un utilisateur", description = "Vue d'ensemble complète des performances d'un utilisateur")
    public ResponseEntity<Map<String, Object>> getUserDashboard(@PathVariable String userId) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Utilisateur {} - Dashboard complet pour l'utilisateur {}", currentUserId, userId);
        
        Map<String, Object> dashboard = performanceAccessService.getDashboardComplet(userId);
        return ResponseEntity.ok(dashboard);
    }

    /**
     * Mon dashboard personnel - Raccourci
     */
    @GetMapping("/my-dashboard")
    @Operation(summary = "Mon dashboard personnel", description = "Vue d'ensemble complète de ses propres performances")
    public ResponseEntity<Map<String, Object>> getMyDashboard() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Mon dashboard personnel - utilisateur {}", currentUserId);
        
        Map<String, Object> dashboard = performanceAccessService.getDashboardComplet(currentUserId);
        return ResponseEntity.ok(dashboard);
    }

    /**
     * Mes projets et leurs performances - Pour Chef de projet uniquement
     */
    @GetMapping("/my-projects")
    @Operation(summary = "Performances de mes projets", description = "Analyser les performances de tous ses projets (chef de projet uniquement)")
    public ResponseEntity<List<ProjectPerformanceStats>> getMyProjectsPerformance() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Utilisateur {} - Performances de mes projets", currentUserId);
        
        List<ProjectPerformanceStats> projectsStats = performanceAccessService.getAllAccessibleProjectsPerformance();
        return ResponseEntity.ok(projectsStats);
    }

    /**
     * Mes modules et leurs performances
     */
    @GetMapping("/my-modules")
    @Operation(summary = "Performances de mes modules", description = "Analyser les performances de tous ses modules")
    public ResponseEntity<List<ModulePerformanceStats>> getMyModulesPerformance() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Utilisateur {} - Performances de mes modules", currentUserId);
        
        List<ModulePerformanceStats> modulesStats = performanceAccessService.getAllAccessibleModulesPerformance();
        return ResponseEntity.ok(modulesStats);
    }

    /**
     * Vue d'ensemble de mes responsabilités
     */
    @GetMapping("/my-overview")
    @Operation(summary = "Vue d'ensemble de mes responsabilités", description = "Synthèse complète de tous les projets, modules et performances sous sa responsabilité")
    public ResponseEntity<Map<String, Object>> getMyOverview() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Utilisateur {} - Vue d'ensemble de mes responsabilités", currentUserId);
        
        Map<String, Object> overview = Map.of(
            "myProjects", performanceAccessService.getAllAccessibleProjectsPerformance(),
            "myModules", performanceAccessService.getAllAccessibleModulesPerformance(),
            "myDashboard", performanceAccessService.getDashboardComplet(currentUserId)
        );
        
        return ResponseEntity.ok(overview);
    }
}