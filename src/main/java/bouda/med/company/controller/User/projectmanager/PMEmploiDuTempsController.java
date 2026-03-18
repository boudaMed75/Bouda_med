package bouda.med.company.controller.User.projectmanager;

import bouda.med.company.DTO.emploidutemps.CreateSeanceRequestDto;
import bouda.med.company.DTO.emploidutemps.EmploiDuTempsRequestDto;
import bouda.med.company.DTO.emploidutemps.EmploiDuTempsResponseDto;
import bouda.med.company.DTO.emploidutemps.SeanceResponseDto;
import bouda.med.company.managerServices.emploidutemps.PMEmploiDuTempsService;
import bouda.med.company.managerServices.emploidutemps.PMSeanceService;
import bouda.med.company.models.Seance;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user/projectmanager/emploi-du-temps")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("isAuthenticated()")
@Tag(name = "Gestion des Emplois du Temps (Chef de Projet)", description = "Opérations de gestion des emplois du temps et séances pour les Chefs de Projet sur leurs projets respectifs.")
public class PMEmploiDuTempsController {

    private final PMEmploiDuTempsService pmEmploiDuTempsService;
    private final PMSeanceService pmSeanceService;

    // ========================================================================
    // GESTION DES EMPLOIS DU TEMPS
    // ========================================================================

    @Operation(summary = "Créer un nouvel emploi du temps", responses = {
            @ApiResponse(responseCode = "201", description = "Emploi du temps créé avec succès", content = @Content(schema = @Schema(implementation = EmploiDuTempsResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide"),
            @ApiResponse(responseCode = "403", description = "Accès refusé - Le projet ne vous appartient pas")
    })
    @PostMapping
    public ResponseEntity<?> createEmploiDuTemps(@RequestBody EmploiDuTempsRequestDto dto) {
        try {
            EmploiDuTempsResponseDto created = pmEmploiDuTempsService.creerEmploiDuTemps(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir un emploi du temps par ID", responses = {
            @ApiResponse(responseCode = "200", description = "Détails de l'emploi du temps"),
            @ApiResponse(responseCode = "403", description = "Accès refusé"),
            @ApiResponse(responseCode = "404", description = "Emploi du temps non trouvé")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getEmploiDuTempsById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(pmEmploiDuTempsService.getEmploiDuTempsById(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir l'emploi du temps pour un projet spécifique", responses = {
            @ApiResponse(responseCode = "200", description = "Emploi du temps du projet")
    })
    @GetMapping("/by-projet/{projetId}")
    public ResponseEntity<?> getEmploiDuTempsParProjet(@PathVariable String projetId) {
        try {
            return ResponseEntity.ok(pmEmploiDuTempsService.getEmploiDuTempsParProjet(projetId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour un emploi du temps", responses = {
            @ApiResponse(responseCode = "200", description = "Emploi du temps mis à jour")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmploiDuTemps(@PathVariable String id, @RequestBody EmploiDuTempsRequestDto dto) {
        try {
            return ResponseEntity.ok(pmEmploiDuTempsService.updateEmploiDuTemps(id, dto));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Activer/Désactiver un emploi du temps")
    @PatchMapping("/{id}/toggle-actif")
    public ResponseEntity<?> toggleActif(@PathVariable String id) {
        try {
            return ResponseEntity.ok(pmEmploiDuTempsService.toggleActif(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Supprimer un emploi du temps", responses = {
            @ApiResponse(responseCode = "204", description = "Emploi du temps supprimé avec succès")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmploiDuTemps(@PathVariable String id) {
        try {
            pmEmploiDuTempsService.deleteEmploiDuTemps(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir les statistiques d'un emploi du temps")
    @GetMapping("/{id}/statistiques")
    public ResponseEntity<?> getStatistiquesEdt(@PathVariable String id) {
        try {
            return ResponseEntity.ok(pmEmploiDuTempsService.getStatistiques(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // ========================================================================
    // GESTION DES SEANCES
    // ========================================================================

    @Operation(summary = "Ajouter une séance à un emploi du temps", responses = {
            @ApiResponse(responseCode = "201", description = "Séance créée")
    })
    @PostMapping("/{edtId}/seances")
    public ResponseEntity<?> ajouterSeance(@PathVariable String edtId, @RequestBody CreateSeanceRequestDto dto) {
        try {
            SeanceResponseDto created = pmSeanceService.ajouterSeance(edtId, dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir toutes les séances d'un emploi du temps")
    @GetMapping("/{edtId}/seances")
    public ResponseEntity<?> getSeancesParEmploi(@PathVariable String edtId) {
        try {
            return ResponseEntity.ok(pmSeanceService.getSeancesParEmploiDuTemps(edtId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir une séance par son ID")
    @GetMapping("/seances/{id}")
    public ResponseEntity<?> getSeanceById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(pmSeanceService.getSeanceById(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir les séances par jour pour un emploi du temps")
    @GetMapping("/{edtId}/seances/jour/{jour}")
    public ResponseEntity<?> getSeancesParJour(@PathVariable String edtId, @PathVariable Seance.JourSemaine jour) {
        try {
            return ResponseEntity.ok(pmSeanceService.getSeancesParJour(edtId, jour));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir les séances par type (COURS/TP)")
    @GetMapping("/{edtId}/seances/type/{type}")
    public ResponseEntity<?> getSeancesParType(@PathVariable String edtId, @PathVariable Seance.TypeSeance type) {
        try {
            return ResponseEntity.ok(pmSeanceService.getSeancesParType(edtId, type));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir les séances d'un module spécifique")
    @GetMapping("/seances/module/{moduleId}")
    public ResponseEntity<?> getSeancesParModule(@PathVariable String moduleId) {
        try {
            return ResponseEntity.ok(pmSeanceService.getSeancesParModule(moduleId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour une séance existante")
    @PutMapping("/seances/{id}")
    public ResponseEntity<?> updateSeance(@PathVariable String id, @RequestBody CreateSeanceRequestDto dto) {
        try {
            return ResponseEntity.ok(pmSeanceService.updateSeance(id, dto));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour le statut d'une séance (PLANIFIEE, EN_COURS, etc.)")
    @PatchMapping("/seances/{id}/status")
    public ResponseEntity<?> updateStatusSeance(@PathVariable String id, @RequestParam Seance.StatusSeance status) {
        try {
            return ResponseEntity.ok(pmSeanceService.updateStatusSeance(id, status));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Assigner un module existant à une séance")
    @PatchMapping("/seances/{id}/assign-module")
    public ResponseEntity<?> assignerModule(@PathVariable String id, @RequestParam String moduleId) {
        try {
            return ResponseEntity.ok(pmSeanceService.assignerModule(id, moduleId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Supprimer une séance")
    @DeleteMapping("/seances/{id}")
    public ResponseEntity<?> deleteSeance(@PathVariable String id) {
        try {
            pmSeanceService.deleteSeance(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Détecter les conflits d'horaire pour une nouvelle séance potentielle")
    @GetMapping("/{edtId}/seances/conflits")
    public ResponseEntity<?> detecterConflits(
            @PathVariable String edtId,
            @RequestParam Seance.JourSemaine jour,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime heureDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime heureFin) {
        try {
            return ResponseEntity.ok(pmSeanceService.detecterConflits(edtId, jour, heureDebut, heureFin));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir les statistiques des séances d'un emploi du temps")
    @GetMapping("/{edtId}/seances/statistiques")
    public ResponseEntity<?> getStatistiquesSeances(@PathVariable String edtId) {
        try {
            return ResponseEntity.ok(pmSeanceService.getStatistiquesSeances(edtId));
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
