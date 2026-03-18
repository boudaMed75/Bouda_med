package bouda.med.company.controller.User;

import bouda.med.company.services.managerService.ChefDeProjetManagerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Contrôleur REST pour la gestion du projet par le Chef de Projet.
 * Tous les endpoints vérifient que l'utilisateur connecté est le chef du projet
 * et que le projet est actif (basé sur les dates).
 */
@RestController
@RequestMapping("/api/v1/chef-projet/{projectId}")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("isAuthenticated()")
public class ChefDeProjetManagerController {

    private final ChefDeProjetManagerService managerService;

    // ========================================================================
    // PROJET
    // ========================================================================

    /**
     * Obtenir les détails complets du projet
     */
    @GetMapping
    public ResponseEntity<?> getProjectDetails(
            @PathVariable String projectId,
            Authentication authentication) {
        try {
            return ResponseEntity.ok(managerService.getProjectDetails(projectId, authentication));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    /**
     * Obtenir les statistiques du projet
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getProjectStatistics(
            @PathVariable String projectId,
            Authentication authentication) {
        try {
            return ResponseEntity.ok(managerService.getProjectStatistics(projectId, authentication));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // ========================================================================
    // ENCADRANTS
    // ========================================================================

    /**
     * Lister tous les encadrants du projet
     */
    @GetMapping("/encadrants")
    public ResponseEntity<?> getAllEncadrantsInProject(
            @PathVariable String projectId,
            Authentication authentication) {
        try {
            return ResponseEntity.ok(managerService.getAllEncadrantsInProject(projectId, authentication));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    /**
     * Détails d'un encadrant et ses modules dans le projet
     */
    @GetMapping("/encadrants/{encadrantId}")
    public ResponseEntity<?> getEncadrantDetails(
            @PathVariable String projectId,
            @PathVariable String encadrantId,
            Authentication authentication) {
        try {
            return ResponseEntity.ok(managerService.getEncadrantDetails(projectId, encadrantId, authentication));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    /**
     * Lister les encadrants disponibles (non assignés dans ce projet)
     */
    @GetMapping("/encadrants/available")
    public ResponseEntity<?> getAvailableEncadrants(
            @PathVariable String projectId,
            Authentication authentication) {
        try {
            return ResponseEntity.ok(managerService.getAvailableEncadrants(projectId, authentication));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    /**
     * Assigner un encadrant à un module
     */
    @PostMapping("/modules/{moduleId}/encadrant/{encadrantId}")
    public ResponseEntity<?> addEncadrantToModule(
            @PathVariable String projectId,
            @PathVariable String moduleId,
            @PathVariable String encadrantId,
            Authentication authentication) {
        try {
            return ResponseEntity
                    .ok(managerService.addEncadrantToModule(projectId, moduleId, encadrantId, authentication));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    /**
     * Retirer un encadrant d'un module
     */
    @DeleteMapping("/modules/{moduleId}/encadrant")
    public ResponseEntity<?> removeEncadrantFromModule(
            @PathVariable String projectId,
            @PathVariable String moduleId,
            Authentication authentication) {
        try {
            return ResponseEntity.ok(managerService.removeEncadrantFromModule(projectId, moduleId, authentication));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    /**
     * Changer l'encadrant d'un module
     */
    @PutMapping("/modules/{moduleId}/encadrant/{encadrantId}")
    public ResponseEntity<?> changeModuleEncadrant(
            @PathVariable String projectId,
            @PathVariable String moduleId,
            @PathVariable String encadrantId,
            Authentication authentication) {
        try {
            return ResponseEntity
                    .ok(managerService.changeModuleEncadrant(projectId, moduleId, encadrantId, authentication));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // ========================================================================
    // MODULES
    // ========================================================================

    /**
     * Lister tous les modules du projet
     */
    @GetMapping("/modules")
    public ResponseEntity<?> getModulesInProject(
            @PathVariable String projectId,
            Authentication authentication) {
        try {
            return ResponseEntity.ok(managerService.getModulesInProject(projectId, authentication));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    /**
     * Détails d'un module spécifique
     */
    @GetMapping("/modules/{moduleId}")
    public ResponseEntity<?> getModuleDetails(
            @PathVariable String projectId,
            @PathVariable String moduleId,
            Authentication authentication) {
        try {
            return ResponseEntity.ok(managerService.getModuleDetails(projectId, moduleId, authentication));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // ========================================================================
    // GESTION DES ERREURS
    // ========================================================================

    private ResponseEntity<?> handleException(Exception e) {
        if (e instanceof ChefDeProjetManagerService.SecurityException) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "ACCESS_DENIED", "message", e.getMessage()));
        }
        if (e instanceof NoSuchElementException) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "NOT_FOUND", "message", e.getMessage()));
        }
        if (e instanceof IllegalStateException) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "PROJECT_INACTIVE", "message", e.getMessage()));
        }
        if (e instanceof IllegalArgumentException) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "BAD_REQUEST", "message", e.getMessage()));
        }
        log.error("Erreur inattendue", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "INTERNAL_ERROR", "message", "Erreur serveur inattendue"));
    }
}
