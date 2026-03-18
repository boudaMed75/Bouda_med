package bouda.med.company.controller.User.projectmanager;

import bouda.med.company.DTO.Renion.AjouterRenionReqDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.Renion.ReporterRenionDto;
import bouda.med.company.DTO.Renion.AnnulerRenionDto;
import bouda.med.company.managerServices.renion.PMRenionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user/projectmanager/renions")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("isAuthenticated()") // Or "hasRole('CHEF_PROJET')" if strictly required. ProjectAccessChecker
                                   // handles auth logic.
@Tag(name = "Gestion des Réunions (Chef de Projet)", description = "Opérations de gestion des réunions pour les Chefs de Projet sur leurs projets respectifs.")
public class PMRenionController {

    private final PMRenionService pmRenionService;

    // --- CRUD DE BASE ---

    @Operation(summary = "Créer une nouvelle réunion", responses = {
            @ApiResponse(responseCode = "201", description = "Réunion créée avec succès", content = @Content(schema = @Schema(implementation = RenionResDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "403", description = "Accès refusé - Le projet ne vous appartient pas")
    })
    @PostMapping
    public ResponseEntity<?> createRenion(@RequestBody AjouterRenionReqDto renionDto) {
        try {
            RenionResDto createdRenion = pmRenionService.createRenion(renionDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdRenion);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir toutes vos réunions", description = "Retourne uniquement les réunions associées aux projets dont vous êtes le chef.", responses = {
            @ApiResponse(responseCode = "200", description = "Liste des réunions (filtrée par PM)")
    })
    @GetMapping
    public ResponseEntity<?> getAllRenions() {
        try {
            List<RenionResDto> renions = pmRenionService.getAllRenions();
            return ResponseEntity.ok(renions);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir une réunion par ID", responses = {
            @ApiResponse(responseCode = "200", description = "Détails de la réunion"),
            @ApiResponse(responseCode = "403", description = "Vous n'êtes pas chef du projet de cette réunion"),
            @ApiResponse(responseCode = "404", description = "Réunion non trouvée")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getRenionById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(pmRenionService.getRenionById(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour une réunion existante", responses = {
            @ApiResponse(responseCode = "200", description = "Réunion mise à jour"),
            @ApiResponse(responseCode = "403", description = "Vous n'avez pas l'autorisation de modifier cette réunion"),
            @ApiResponse(responseCode = "404", description = "Réunion non trouvée")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRenion(
            @PathVariable String id,
            @RequestBody AjouterRenionReqDto renionDto) {
        try {
            RenionResDto updatedRenion = pmRenionService.updateRenion(id, renionDto);
            return ResponseEntity.ok(updatedRenion);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Supprimer une réunion par ID", responses = {
            @ApiResponse(responseCode = "204", description = "Réunion supprimée avec succès"),
            @ApiResponse(responseCode = "403", description = "Vous n'avez pas l'autorisation de supprimer cette réunion"),
            @ApiResponse(responseCode = "404", description = "Réunion non trouvée")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRenion(@PathVariable String id) {
        try {
            pmRenionService.deleteRenion(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // --- REUNION STATUS MANAGEMENT ---

    @Operation(summary = "Reporter une réunion", description = "Permet de changer la date/heure/lieu et éventuellement réinitialiser les participants.", responses = {
            @ApiResponse(responseCode = "200", description = "Réunion reportée avec succès"),
            @ApiResponse(responseCode = "403", description = "Accès refusé"),
            @ApiResponse(responseCode = "404", description = "Réunion introuvable")
    })
    @PatchMapping("/{id}/reporter")
    public ResponseEntity<?> reporterRenion(
            @PathVariable String id,
            @RequestBody ReporterRenionDto reportDto) {
        try {
            RenionResDto updatedRenion = pmRenionService.reporterRenion(id, reportDto);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Réunion reportée avec succès",
                    "renion", updatedRenion));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Annuler une réunion", description = "Passe la réunion au statut annulé (Soft Delete).", responses = {
            @ApiResponse(responseCode = "200", description = "Réunion annulée avec succès"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PatchMapping("/{id}/annuler")
    public ResponseEntity<?> annulerRenion(
            @PathVariable String id,
            @RequestBody AnnulerRenionDto annulerDto) {
        try {
            pmRenionService.annulerRenion(id, annulerDto);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Réunion annulée avec succès"));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // --- AUTRES ENDPOINTS CIBLES ---

    @Operation(summary = "Obtenir les réunions d'un projet spécifique", description = "Vérifie également que vous êtes le chef de ce projet.", responses = {
            @ApiResponse(responseCode = "200", description = "Liste des réunions pour le projet"),
            @ApiResponse(responseCode = "403", description = "Accès au projet refusé")
    })
    @GetMapping("/by-projet/{projetId}")
    public ResponseEntity<?> getRenionsByProjetId(@PathVariable String projetId) {
        try {
            List<RenionResDto> renions = pmRenionService.getRenionsByProjet(projetId);
            return ResponseEntity.ok(renions);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // --- GESTION DES PARTICIPANTS ---

    @Operation(summary = "Assigner des encadrants à une réunion", description = "Uniquement pour les réunions de vos projets.", responses = {
            @ApiResponse(responseCode = "200", description = "Encadrants assignés"),
            @ApiResponse(responseCode = "403", description = "Vous n'avez pas accès à cette réunion")
    })
    @PostMapping("/{reunionId}/assign-supervisors")
    public ResponseEntity<?> assignSupervisorsToMeeting(
            @PathVariable String reunionId,
            @RequestBody Map<String, Object> assignmentData) {
        try {
            List<String> supervisorIds = (List<String>) assignmentData.get("supervisorIds");

            if (supervisorIds == null || supervisorIds.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "error", "La liste des encadrants ne peut pas être vide"));
            }

            Map<String, Object> result = pmRenionService.assignSupervisorsToMeeting(reunionId, supervisorIds);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir les encadrants assignés", responses = {
            @ApiResponse(responseCode = "200", description = "Liste des encadrants")
    })
    @GetMapping("/{reunionId}/assigned-supervisors")
    public ResponseEntity<?> getAssignedSupervisors(@PathVariable String reunionId) {
        try {
            List<Map<String, Object>> supervisors = pmRenionService.getAssignedSupervisors(reunionId);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "supervisors", supervisors,
                    "count", supervisors.size()));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir les encadrants disponibles pour un de vos projets", responses = {
            @ApiResponse(responseCode = "200", description = "Liste des encadrants liés au projet")
    })
    @GetMapping("/project/{projectId}/available-supervisors")
    public ResponseEntity<?> getAvailableSupervisorsForProject(@PathVariable String projectId) {
        try {
            List<Map<String, Object>> supervisors = pmRenionService.getAvailableSupervisorsForProject(projectId);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "supervisors", supervisors,
                    "count", supervisors.size()));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Retirer un encadrant d'une réunion", responses = {
            @ApiResponse(responseCode = "200", description = "Encadrant retiré"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @DeleteMapping("/{reunionId}/remove-supervisor/{supervisorId}")
    public ResponseEntity<?> removeSupervisorFromMeeting(
            @PathVariable String reunionId,
            @PathVariable String supervisorId) {
        try {
            Map<String, Object> result = pmRenionService.removeSupervisorFromMeeting(reunionId, supervisorId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // ========================================================================
    // GESTION DES ERREURS
    // ========================================================================

    private ResponseEntity<?> handleException(Exception e) {
        if (e.getMessage() != null && e.getMessage().contains("non trouvé") || e.getMessage().contains("introuvable")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "NOT_FOUND", "message", e.getMessage()));
        }
        if (e.getClass().getSimpleName().equals("UnauthorizedOperationException")
                || (e.getMessage() != null && e.getMessage().contains("Accès refusé"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "FORBIDDEN", "message", e.getMessage()));
        }

        log.error("Erreur inattendue", e);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "BAD_REQUEST", "message", e.getMessage()));
    }
}
