package bouda.med.company.controller.User.projectmanager;

import bouda.med.company.managerServices.encadrantModuleService.EncadrantModuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Contrôleur REST pour la gestion des encadrants et leurs modules.
 * Permet de récupérer les encadrants avec leurs modules et vice versa.
 */

@RestController
@RequestMapping("/api/v1/user/projectmanager/encadrant-modules")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("isAuthenticated()")
public class PMEncadrantModuleController {

    private final EncadrantModuleService encadrantModuleService;

    // ========================================================================
    // ENCADRANTS AVEC LEURS MODULES
    // ========================================================================

    /**
     * Récupère tous les encadrants avec la liste de leurs modules.
     */
    @GetMapping("/encadrants")
    public ResponseEntity<?> getAllEncadrantsWithModules() {
        try {
            return ResponseEntity.ok(encadrantModuleService.getAllEncadrantsWithModules());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    /**
     * Récupère un encadrant par son ID avec la liste de ses modules.
     */
    @GetMapping("/encadrants/{encadrantId}")
    public ResponseEntity<?> getEncadrantWithModules(@PathVariable String encadrantId) {
        try {
            return ResponseEntity.ok(encadrantModuleService.getEncadrantWithModules(encadrantId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // ========================================================================
    // MODULES AVEC LEUR ENCADRANT
    // ========================================================================

    /**
     * Récupère tous les modules avec leur encadrant.
     */
    @GetMapping("/modules")
    public ResponseEntity<?> getAllModulesWithEncadrant() {
        try {
            return ResponseEntity.ok(encadrantModuleService.getAllModulesWithEncadrant());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    /**
     * Récupère un module par son ID avec son encadrant.
     */
    @GetMapping("/modules/{moduleId}")
    public ResponseEntity<?> getModuleWithEncadrant(@PathVariable String moduleId) {
        try {
            return ResponseEntity.ok(encadrantModuleService.getModuleWithEncadrant(moduleId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // ========================================================================
    // GESTION DES ERREURS
    // ========================================================================

    private ResponseEntity<?> handleException(Exception e) {
        if (e instanceof NoSuchElementException) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "NOT_FOUND", "message", e.getMessage()));
        }
        if (e instanceof RuntimeException) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "BAD_REQUEST", "message", e.getMessage()));
        }
        log.error("Erreur inattendue", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "INTERNAL_ERROR", "message", "Erreur serveur inattendue"));
    }
}
