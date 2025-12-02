package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.projet.ProjectHierarchyDto;
import bouda.med.company.services.Projet.ProjectHierarchyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/v1/admin/project-hierarchy")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class ProjectHierarchyController {

    private final ProjectHierarchyService projectHierarchyService;

    /**
     * Récupère tous les projets avec leur hiérarchie complète et crée les structures de dossiers
     */
    @GetMapping("/all")
    public ResponseEntity<List<ProjectHierarchyDto>> getAllProjectsWithHierarchy() {
        try {
            log.info("Demande de récupération de tous les projets avec hiérarchie");
            List<ProjectHierarchyDto> projects = projectHierarchyService.getAllProjectsWithHierarchy();
            
            log.info("Retour de {} projets avec hiérarchie", projects.size());
            return ResponseEntity.ok(projects);
            
        } catch (Exception e) {
            log.error("Erreur lors de la récupération de tous les projets avec hiérarchie", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupère les projets actifs avec leur hiérarchie
     */
    @GetMapping("/active")
    public ResponseEntity<List<ProjectHierarchyDto>> getActiveProjectsWithHierarchy() {
        try {
            log.info("Demande de récupération des projets actifs avec hiérarchie");
            List<ProjectHierarchyDto> projects = projectHierarchyService.getActiveProjectsWithHierarchy();
            
            log.info("Retour de {} projets actifs avec hiérarchie", projects.size());
            return ResponseEntity.ok(projects);
            
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des projets actifs avec hiérarchie", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupère un projet spécifique avec sa hiérarchie
     */
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectHierarchyDto> getProjectWithHierarchy(@PathVariable String projectId) {
        try {
            log.info("Demande de récupération du projet {} avec hiérarchie", projectId);
            
            return projectHierarchyService.getProjectWithHierarchy(projectId)
                    .map(project -> {
                        log.info("Projet {} trouvé avec hiérarchie", projectId);
                        return ResponseEntity.ok(project);
                    })
                    .orElseGet(() -> {
                        log.warn("Projet {} non trouvé", projectId);
                        return ResponseEntity.notFound().build();
                    });
                    
        } catch (Exception e) {
            log.error("Erreur lors de la récupération du projet {} avec hiérarchie", projectId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Force la création de toutes les structures de dossiers manquantes
     */
    @PostMapping("/ensure-all-structures")
    public ResponseEntity<Map<String, Object>> ensureAllProjectsFolderStructures() {
        try {
            log.info("Demande de création de toutes les structures de dossiers manquantes");
            
            projectHierarchyService.ensureAllProjectsFolderStructures();
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Toutes les structures de dossiers ont été vérifiées et créées si nécessaire");
            response.put("timestamp", new java.util.Date());
            
            log.info("Création de toutes les structures de dossiers terminée");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erreur lors de la création de toutes les structures de dossiers", e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Erreur lors de la création des structures de dossiers");
            errorResponse.put("error", e.getMessage());
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Récupère les statistiques des projets et structures
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getProjectHierarchyStats() {
        try {
            List<ProjectHierarchyDto> allProjects = projectHierarchyService.getAllProjectsWithHierarchy();
            
            int totalProjects = allProjects.size();
            int activeProjects = (int) allProjects.stream()
                    .filter(ProjectHierarchyDto::getIsActive)
                    .count();
            int projectsWithFolders = (int) allProjects.stream()
                    .filter(ProjectHierarchyDto::getFoldersCreated)
                    .count();
            int totalModules = allProjects.stream()
                    .mapToInt(ProjectHierarchyDto::getTotalModules)
                    .sum();
            int totalSubModules = allProjects.stream()
                    .mapToInt(ProjectHierarchyDto::getTotalSubModules)
                    .sum();
            long totalFiles = allProjects.stream()
                    .mapToLong(p -> p.getTotalFiles() != null ? p.getTotalFiles() : 0L)
                    .sum();
            long totalSizeBytes = allProjects.stream()
                    .mapToLong(p -> p.getTotalSizeBytes() != null ? p.getTotalSizeBytes() : 0L)
                    .sum();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalProjects", totalProjects);
            stats.put("activeProjects", activeProjects);
            stats.put("inactiveProjects", totalProjects - activeProjects);
            stats.put("projectsWithFolders", projectsWithFolders);
            stats.put("projectsWithoutFolders", totalProjects - projectsWithFolders);
            stats.put("totalModules", totalModules);
            stats.put("totalSubModules", totalSubModules);
            stats.put("totalFiles", totalFiles);
            stats.put("totalSizeBytes", totalSizeBytes);
            stats.put("averageModulesPerProject", totalProjects > 0 ? (double) totalModules / totalProjects : 0);
            stats.put("averageSubModulesPerProject", totalProjects > 0 ? (double) totalSubModules / totalProjects : 0);
            
            log.info("Statistiques des projets générées: {} projets, {} modules, {} sous-modules", 
                    totalProjects, totalModules, totalSubModules);
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            log.error("Erreur lors de la génération des statistiques", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Endpoint par défaut - retourne tous les projets avec hiérarchie
     */
    @GetMapping
    public ResponseEntity<List<ProjectHierarchyDto>> getDefaultProjectsWithHierarchy() {
        return getAllProjectsWithHierarchy();
    }
    
    /**
     * Crée les structures de dossiers pour un projet spécifique
     */
    @PostMapping("/{projectId}/create-folder-structure")
    public ResponseEntity<Map<String, Object>> createFolderStructureForProject(@PathVariable String projectId) {
        try {
            log.info("Demande de création de la structure de dossiers pour le projet {}", projectId);
            
            projectHierarchyService.createFolderStructureForProject(projectId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Structure de dossiers créée avec succès pour le projet " + projectId);
            response.put("projectId", projectId);
            response.put("timestamp", new java.util.Date());
            
            log.info("Structure de dossiers créée pour le projet {}", projectId);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erreur lors de la création de la structure de dossiers pour le projet {}", projectId, e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Erreur lors de la création de la structure de dossiers pour le projet " + projectId);
            errorResponse.put("projectId", projectId);
            errorResponse.put("error", e.getMessage());
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * Crée les structures de dossiers pour tous les projets
     */
    @PostMapping("/create-all-folder-structures")
    public ResponseEntity<Map<String, Object>> createAllFolderStructures() {
        try {
            log.info("Demande de création des structures de dossiers pour tous les projets");
            
            projectHierarchyService.createAllFolderStructures();
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Structures de dossiers créées avec succès pour tous les projets");
            response.put("timestamp", new java.util.Date());
            
            log.info("Structures de dossiers créées pour tous les projets");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erreur lors de la création des structures de dossiers pour tous les projets", e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Erreur lors de la création des structures de dossiers pour tous les projets");
            errorResponse.put("error", e.getMessage());
            
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}