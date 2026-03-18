package bouda.med.company.controller.User.projectmanager.health;

import bouda.med.company.managerServices.health.tp.TpHealthAlert;
import bouda.med.company.managerServices.health.tp.TpHealthService;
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
 * Travaux Pratiques (TP) pour le chef de projet.
 *
 * <p>
 * Un sous-module est considéré "en bonne santé" (côté TPs) lorsque le nombre 
 * de TPs créés est au moins égal au nombre de semaines écoulées depuis sa date de début.
 * Dans le cas contraire, une {@link TpHealthAlert} est retournée.
 * </p>
 *
 * <p>
 * Base URL : {@code /api/v1/user/projectmanager/health/tp}
 * </p>
 */
@RestController
@RequestMapping("/api/v1/user/projectmanager/health/tp")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Project Manager - Health des Travaux Pratiques", description = "API de vérification de la santé des TPs : contrôle que le nombre de TPs créés correspond bien au nombre de semaines écoulées.")
public class PMTpHealthController {

    private final TpHealthService tpHealthService;

    // =========================================================================
    // CHECK D'UN SOUS-MODULE SPÉCIFIQUE
    // =========================================================================

    @Operation(summary = "Vérifier la santé des TPs d'un sous-module", description = "Contrôle si le nombre de TPs créés dans ce sous-module est suffisant "
            + "par rapport au nombre de semaines écoulées depuis sa date de début. "
            + "Retourne `null` (HTTP 204) s'il est en bonne santé, "
            + "ou une alerte (HTTP 200) si des TPs manquent.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sous-module en retard sur les TPs : alerte retournée", content = @Content(schema = @Schema(implementation = TpHealthAlert.class))),
            @ApiResponse(responseCode = "204", description = "Sous-module en bonne santé, aucune alerte", content = @Content),
            @ApiResponse(responseCode = "404", description = "Sous-module introuvable", content = @Content),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou accès non autorisé", content = @Content)
    })
    @GetMapping("/{sousModuleId}")
    public ResponseEntity<?> checkSousModule(
            @Parameter(description = "Identifiant du sous-module à vérifier", required = true) @PathVariable String sousModuleId) {
        try {
            TpHealthAlert alert = tpHealthService.checkSousModule(sousModuleId);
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

    @Operation(summary = "Vérifier la santé des TPs de tous les sous-modules d'un module", description = "Parcourt l'ensemble des sous-modules d'un module donné et retourne "
            + "la liste des alertes pour ceux qui n'ont pas suffisamment de TPs. "
            + "La liste est vide si tous les sous-modules sont en bonne santé.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des alertes (vide si tout est sain)", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TpHealthAlert.class)))),
            @ApiResponse(responseCode = "404", description = "Module introuvable", content = @Content),
            @ApiResponse(responseCode = "400", description = "Accès non autorisé à ce module", content = @Content)
    })
    @GetMapping("/module/{moduleId}")
    public ResponseEntity<?> checkModule(
            @Parameter(description = "Identifiant du module parent", required = true) @PathVariable String moduleId) {
        try {
            List<TpHealthAlert> alerts = tpHealthService.checkModule(moduleId);
            return ResponseEntity.ok(alerts);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // =========================================================================
    // CHECK DE TOUS LES SOUS-MODULES D'UN PROJET
    // =========================================================================

    @Operation(summary = "Vérifier la santé des TPs de tous les sous-modules d'un projet", description = "Parcourt l'ensemble des sous-modules du projet et retourne "
            + "la liste des alertes pour ceux qui n'ont pas suffisamment de TPs. "
            + "Utilisé pour obtenir une vue globale de l'avancement des TPs sur le projet. "
            + "La liste est vide si tous les sous-modules sont en bonne santé.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des alertes pour l'ensemble du projet (vide si tout est sain)", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TpHealthAlert.class)))),
            @ApiResponse(responseCode = "404", description = "Projet introuvable", content = @Content),
            @ApiResponse(responseCode = "403", description = "Accès refusé : vous n'êtes pas le chef de ce projet", content = @Content),
            @ApiResponse(responseCode = "400", description = "Requête invalide", content = @Content)
    })
    @GetMapping("/projet/{projectId}")
    public ResponseEntity<?> checkProject(
            @Parameter(description = "Identifiant du projet", required = true) @PathVariable String projectId) {
        try {
            List<TpHealthAlert> alerts = tpHealthService.checkProject(projectId);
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
        log.error("Erreur inattendue dans PMTpHealthController", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "INTERNAL_ERROR", "message", "Erreur serveur inattendue"));
    }
}
