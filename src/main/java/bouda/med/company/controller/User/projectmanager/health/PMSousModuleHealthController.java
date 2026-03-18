package bouda.med.company.controller.User.projectmanager.health;

import bouda.med.company.managerServices.health.sousModule.SousModuleHealthAlert;
import bouda.med.company.managerServices.health.sousModule.SousModuleHealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Contrôleur REST exposant les vérifications de santé (health check) des
 * sous-modules
 * pour le chef de projet.
 *
 * <p>
 * Un sous-module est considéré "en bonne santé" lorsque le nombre de chapitres
 * créés
 * est au moins égal au nombre de semaines écoulées depuis sa date de début.
 * Dans le cas contraire, une {@link SousModuleHealthAlert} est retournée.
 * </p>
 *
 * <p>
 * Base URL : {@code /api/v1/user/projectmanager/health/sous-modules}
 * </p>
 */
@RestController
@RequestMapping("/api/v1/user/projectmanager/health/sous-modules")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Project Manager - Health des Sous-Modules", description = "API de vérification de la santé des sous-modules : contrôle que le nombre de chapitres créés correspond bien au nombre de semaines écoulées depuis la date de début.")
public class PMSousModuleHealthController {

    private final SousModuleHealthService sousModuleHealthService;

    // =========================================================================
    // CHECK D'UN SOUS-MODULE SPÉCIFIQUE
    // =========================================================================

    @Operation(summary = "Vérifier la santé d'un sous-module", description = "Contrôle si le nombre de chapitres créés dans ce sous-module est suffisant "
            + "par rapport au nombre de semaines écoulées depuis sa date de début. "
            + "Retourne `null` (HTTP 204) si le sous-module est en bonne santé, "
            + "ou une alerte (HTTP 200) si des chapitres manquent.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sous-module en retard : alerte retournée", content = @Content(schema = @Schema(implementation = SousModuleHealthAlert.class))),
            @ApiResponse(responseCode = "204", description = "Sous-module en bonne santé, aucune alerte", content = @Content),
            @ApiResponse(responseCode = "404", description = "Sous-module introuvable", content = @Content),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou accès non autorisé", content = @Content)
    })
    @GetMapping("/{sousModuleId}")
    public ResponseEntity<?> checkSousModule(
            @Parameter(description = "Identifiant du sous-module à vérifier", required = true) @PathVariable String sousModuleId) {
        try {
            SousModuleHealthAlert alert = sousModuleHealthService.checkSousModule(sousModuleId);
            if (alert == null) {
                return ResponseEntity.noContent().build(); // 204 → sous-module sain
            }
            return ResponseEntity.ok(alert); // 200 → alerte
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // =========================================================================
    // CHECK DE TOUS LES SOUS-MODULES D'UN MODULE
    // =========================================================================

    @Operation(summary = "Vérifier la santé de tous les sous-modules d'un module", description = "Parcourt l'ensemble des sous-modules d'un module donné et retourne "
            + "la liste des alertes pour ceux qui n'ont pas suffisamment de chapitres. "
            + "La liste est vide si tous les sous-modules sont en bonne santé.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des alertes (vide si tout est sain)", content = @Content(array = @ArraySchema(schema = @Schema(implementation = SousModuleHealthAlert.class)))),
            @ApiResponse(responseCode = "404", description = "Module introuvable", content = @Content),
            @ApiResponse(responseCode = "400", description = "Accès non autorisé à ce module", content = @Content)
    })
    @GetMapping("/module/{moduleId}")
    public ResponseEntity<?> checkModule(
            @Parameter(description = "Identifiant du module parent", required = true) @PathVariable String moduleId) {
        try {
            List<SousModuleHealthAlert> alerts = sousModuleHealthService.checkModule(moduleId);
            return ResponseEntity.ok(alerts);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // =========================================================================
    // CHECK DE TOUS LES SOUS-MODULES D'UN PROJET
    // =========================================================================

    @Operation(summary = "Vérifier la santé de tous les sous-modules d'un projet", description = "Parcourt l'ensemble des sous-modules du projet et retourne "
            + "la liste des alertes pour ceux qui n'ont pas suffisamment de chapitres. "
            + "Utilisé pour obtenir une vue globale de l'avancement du projet. "
            + "La liste est vide si tous les sous-modules sont en bonne santé.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des alertes pour l'ensemble du projet (vide si tout est sain)", content = @Content(array = @ArraySchema(schema = @Schema(implementation = SousModuleHealthAlert.class)))),
            @ApiResponse(responseCode = "404", description = "Projet introuvable", content = @Content),
            @ApiResponse(responseCode = "403", description = "Accès refusé : vous n'êtes pas le chef de ce projet", content = @Content),
            @ApiResponse(responseCode = "400", description = "Requête invalide", content = @Content)
    })
    @GetMapping("/projet/{projectId}")
    public ResponseEntity<?> checkProject(
            @Parameter(description = "Identifiant du projet", required = true) @PathVariable String projectId) {
        try {
            List<SousModuleHealthAlert> alerts = sousModuleHealthService.checkProject(projectId);
            return ResponseEntity.ok(alerts);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // =========================================================================
    // GESTION DES ERREURS
    // =========================================================================

    private ResponseEntity<?> handleException(Exception e) {
        if (e instanceof NoSuchElementException) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "NOT_FOUND", "message", e.getMessage()));
        }
        if (e instanceof SecurityException) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "FORBIDDEN", "message", e.getMessage()));
        }
        if (e instanceof RuntimeException) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "BAD_REQUEST", "message", e.getMessage()));
        }
        log.error("Erreur inattendue dans PMSousModuleHealthController", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "INTERNAL_ERROR", "message", "Erreur serveur inattendue"));
    }
}
