// package bouda.med.company.controller.Admin;

// import bouda.med.company.services.Projet.ProjectHierarchyService;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize;
// import org.springframework.web.bind.annotation.*;

// import java.util.HashMap;
// import java.util.Map;

// @RestController
// @RequestMapping("/api/v1/admin/folder-test")
// @PreAuthorize("hasRole('ADMIN')")
// @RequiredArgsConstructor
// @Slf4j
// public class FolderStructureTestController {

//     private final ProjectHierarchyService projectHierarchyService;

//     /**
//      * Test endpoint to create folder structure for a specific project
//      */
//     @PostMapping("/create-structure/{projectId}")
//     public ResponseEntity<Map<String, Object>> testCreateFolderStructure(@PathVariable String projectId) {
//         try {
//             log.info("Test de création de la structure de dossiers pour le projet {}", projectId);
            
//             projectHierarchyService.createFolderStructureForProject(projectId);
            
//             Map<String, Object> response = new HashMap<>();
//             response.put("status", "success");
//             response.put("message", "Structure de dossiers créée avec succès pour le projet " + projectId);
//             response.put("projectId", projectId);
            
//             log.info("Test réussi pour la création de la structure de dossiers du projet {}", projectId);
//             return ResponseEntity.ok(response);
            
//         } catch (Exception e) {
//             log.error("Erreur lors du test de création de la structure de dossiers pour le projet {}", projectId, e);
            
//             Map<String, Object> response = new HashMap<>();
//             response.put("status", "error");
//             response.put("message", "Erreur lors du test: " + e.getMessage());
//             response.put("projectId", projectId);
            
//             return ResponseEntity.internalServerError().body(response);
//         }
//     }

//     /**
//      * Test endpoint to create folder structures for all projects
//      */
//     @PostMapping("/create-all-structures")
//     public ResponseEntity<Map<String, Object>> testCreateAllFolderStructures() {
//         try {
//             log.info("Test de création des structures de dossiers pour tous les projets");
            
//             projectHierarchyService.createAllFolderStructures();
            
//             Map<String, Object> response = new HashMap<>();
//             response.put("status", "success");
//             response.put("message", "Structures de dossiers créées avec succès pour tous les projets");
            
//             log.info("Test réussi pour la création des structures de dossiers pour tous les projets");
//             return ResponseEntity.ok(response);
            
//         } catch (Exception e) {
//             log.error("Erreur lors du test de création des structures de dossiers pour tous les projets", e);
            
//             Map<String, Object> response = new HashMap<>();
//             response.put("status", "error");
//             response.put("message", "Erreur lors du test: " + e.getMessage());
            
//             return ResponseEntity.internalServerError().body(response);
//         }
//     }
// }