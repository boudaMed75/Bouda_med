// package bouda.med.company.controller.User;

// import bouda.med.company.DTO.projet.ProjectHierarchyDto;
// import bouda.med.company.services.Projet.ProjectHierarchyService;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize;
// import org.springframework.web.bind.annotation.*;

// import java.util.List;
// import java.util.Map;
// import java.util.HashMap;

// @RestController
// @RequestMapping("/api/v1/user/project-hierarchy")
// @PreAuthorize("hasRole('USER')")
// @RequiredArgsConstructor
// @Slf4j
// public class UserProjectHierarchyController {

//     private final ProjectHierarchyService projectHierarchyService;

//     /**
//      * Récupère les projets de l'utilisateur connecté avec leur hiérarchie
//      */
//     @GetMapping("/my-projects")
//     public ResponseEntity<List<ProjectHierarchyDto>> getMyProjectsWithHierarchy() {
//         try {
//             log.info("Demande de récupération des projets de l'utilisateur avec hiérarchie");
//             List<ProjectHierarchyDto> projects = projectHierarchyService.getCurrentUserProjectsWithHierarchy();
            
//             log.info("Retour de {} projets utilisateur avec hiérarchie", projects.size());
//             return ResponseEntity.ok(projects);
            
//         } catch (Exception e) {
//             log.error("Erreur lors de la récupération des projets utilisateur avec hiérarchie", e);
//             return ResponseEntity.internalServerError().build();
//         }
//     }

//     /**
//      * Récupère un projet spécifique de l'utilisateur avec sa hiérarchie
//      */
//     @GetMapping("/my-projects/{projectId}")
//     public ResponseEntity<ProjectHierarchyDto> getMyProjectWithHierarchy(@PathVariable String projectId) {
//         try {
//             log.info("Demande de récupération du projet {} avec hiérarchie pour l'utilisateur", projectId);
            
//             return projectHierarchyService.getProjectWithHierarchy(projectId)
//                     .map(project -> {
//                         log.info("Projet {} trouvé avec hiérarchie", projectId);
//                         return ResponseEntity.ok(project);
//                     })
//                     .orElseGet(() -> {
//                         log.warn("Projet {} non trouvé", projectId);
//                         return ResponseEntity.notFound().build();
//                     });
                    
//         } catch (Exception e) {
//             log.error("Erreur lors de la récupération du projet {} avec hiérarchie", projectId, e);
//             return ResponseEntity.internalServerError().build();
//         }
//     }

//     /**
//      * Récupère les statistiques des projets de l'utilisateur
//      */
//     @GetMapping("/my-stats")
//     public ResponseEntity<Map<String, Object>> getMyProjectStats() {
//         try {
//             List<ProjectHierarchyDto> myProjects = projectHierarchyService.getCurrentUserProjectsWithHierarchy();
            
//             int totalProjects = myProjects.size();
//             int activeProjects = (int) myProjects.stream()
//                     .filter(ProjectHierarchyDto::getIsActive)
//                     .count();
//             int projectsWithFolders = (int) myProjects.stream()
//                     .filter(ProjectHierarchyDto::getFoldersCreated)
//                     .count();
//             int totalModules = myProjects.stream()
//                     .mapToInt(ProjectHierarchyDto::getTotalModules)
//                     .sum();
//             int totalSubModules = myProjects.stream()
//                     .mapToInt(ProjectHierarchyDto::getTotalSubModules)
//                     .sum();
//             long totalFiles = myProjects.stream()
//                     .mapToLong(p -> p.getTotalFiles() != null ? p.getTotalFiles() : 0L)
//                     .sum();
            
//             Map<String, Object> stats = new HashMap<>();
//             stats.put("totalProjects", totalProjects);
//             stats.put("activeProjects", activeProjects);
//             stats.put("inactiveProjects", totalProjects - activeProjects);
//             stats.put("projectsWithFolders", projectsWithFolders);
//             stats.put("totalModules", totalModules);
//             stats.put("totalSubModules", totalSubModules);
//             stats.put("totalFiles", totalFiles);
//             stats.put("hasProjects", totalProjects > 0);
//             stats.put("hasActiveProjects", activeProjects > 0);
            
//             log.info("Statistiques utilisateur générées: {} projets, {} modules", totalProjects, totalModules);
//             return ResponseEntity.ok(stats);
            
//         } catch (Exception e) {
//             log.error("Erreur lors de la génération des statistiques utilisateur", e);
//             return ResponseEntity.internalServerError().build();
//         }
//     }

//     /**
//      * Endpoint par défaut - retourne les projets de l'utilisateur avec hiérarchie
//      */
//     @GetMapping
//     public ResponseEntity<List<ProjectHierarchyDto>> getDefaultMyProjectsWithHierarchy() {
//         return getMyProjectsWithHierarchy();
//     }
// }